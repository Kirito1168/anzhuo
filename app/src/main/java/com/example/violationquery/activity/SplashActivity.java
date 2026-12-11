package com.example.violationquery.activity;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ConfigurationInfo;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Choreographer;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.violationquery.R;
import com.example.violationquery.util.AppPrefs;
import com.google.android.filament.Box;
import com.google.android.filament.Camera;
import com.google.android.filament.Engine;
import com.google.android.filament.EntityManager;
import com.google.android.filament.LightManager;
import com.google.android.filament.Renderer;
import com.google.android.filament.Scene;
import com.google.android.filament.SwapChain;
import com.google.android.filament.Viewport;
import com.google.android.filament.gltfio.AssetLoader;
import com.google.android.filament.gltfio.FilamentAsset;
import com.google.android.filament.gltfio.MaterialProvider;
import com.google.android.filament.gltfio.ResourceLoader;
import com.google.android.filament.gltfio.UbershaderProvider;
import com.google.android.filament.utils.Utils;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;

/**
 * 启动页：用 Google Filament 真实渲染一辆跑车模型的 360° 环绕展示，并播放引擎点火音效。
 * 三级兜底：GLES3.0 不可用 / 渲染异常 / 超时，都会落到「渐变底 + 品牌文案」并正常进入主流程。
 */
public class SplashActivity extends AppCompatActivity
        implements SurfaceHolder.Callback, Choreographer.FrameCallback {

    /** 启动页最长驻留时间，到点无条件进入下一步 */
    private static final long HOLD_MS = 4200L;
    /** 车模环绕一圈的秒数 */
    private static final float REVOLUTION_SECONDS = 4.6f;
    /** 模型资源 */
    private static final String MODEL_ASSET = "car.glb";

    /** Filament 原生库初始化结果，失败时整页降级 */
    private static final boolean FILAMENT_READY;

    static {
        boolean ready;
        try {
            Utils.INSTANCE.init();
            ready = true;
        } catch (Throwable t) {
            ready = false;
        }
        FILAMENT_READY = ready;
    }

    private SurfaceView surfaceCar;
    private TextView tvLoading;
    private View loadingRow;

    private MediaPlayer engineSound;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean navigated;

    private Engine engine;
    private Renderer renderer;
    private Scene scene;
    private com.google.android.filament.View filaView;
    private Camera camera;
    private int cameraEntity;
    private SwapChain swapChain;
    private MaterialProvider materialProvider;
    private AssetLoader assetLoader;
    private ResourceLoader resourceLoader;
    private FilamentAsset asset;
    private int[] lightEntities = new int[0];

    private final float[] center = {0f, 0f, 0f};
    private float radius = 1f;
    /** 车模水平包围半对角，环绕任意朝向下的最大水平投影 */
    private float halfDiagXZ = 1f;
    private long startNanos;
    private boolean rendering;
    /** 连续出帧失败次数，用于 EGL 异常时自动降级 */
    private int emptyFrames;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_splash);
        getWindow().setStatusBarColor(getColor(R.color.splashBackgroundTop));
        getWindow().setNavigationBarColor(getColor(R.color.splashBackgroundBottom));

        surfaceCar = findViewById(R.id.surface_car);
        tvLoading = findViewById(R.id.tv_loading);
        loadingRow = findViewById(R.id.loading_row);

        surfaceCar.getHolder().addCallback(this);

        handler.postDelayed(this::goNext, HOLD_MS);
    }

    // ---------------- 音频 ----------------

    private void playEngineSound() {
        try {
            engineSound = MediaPlayer.create(this, R.raw.engine_start);
            if (engineSound != null) {
                engineSound.setVolume(0.85f, 0.85f);
                engineSound.start();
                engineSound.setOnCompletionListener(mp -> releaseEngineSound());
            }
        } catch (Throwable ignored) {
            engineSound = null;
        }
    }

    private void releaseEngineSound() {
        if (engineSound != null) {
            try {
                engineSound.release();
            } catch (Throwable ignored) {
                // 释放失败无需处理
            }
            engineSound = null;
        }
    }

    // ---------------- 3D 渲染 ----------------

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        setupRenderer(holder.getSurface());
        startLoop();
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        if (filaView != null && width > 0 && height > 0) {
            filaView.setViewport(new Viewport(0, 0, width, height));
        }
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        rendering = false;
        Choreographer.getInstance().removeFrameCallback(this);
        destroySwapChain();
    }

    private void setupRenderer(Surface surface) {
        if (!FILAMENT_READY || !supportsGles3()) {
            degrade3D();
            return;
        }
        try {
            engine = Engine.create();
            renderer = engine.createRenderer();
            // 显式清屏：否则每帧丢弃颜色缓冲、内容未定义，背景会出现随机噪点。
            // 清屏色按线性空间给出，经色调映射 + sRGB 编码后落在 @color/splashBackgroundTop (#0B1B33) 附近
            Renderer.ClearOptions co = new Renderer.ClearOptions();
            co.clear = true;
            co.clearColor = new float[]{0.0118f, 0.0268f, 0.0573f, 1f};
            renderer.setClearOptions(co);
            scene = engine.createScene();
            filaView = engine.createView();
            filaView.setScene(scene);
            filaView.setBlendMode(com.google.android.filament.View.BlendMode.OPAQUE);
            filaView.setPostProcessingEnabled(true);
            filaView.setAntiAliasing(com.google.android.filament.View.AntiAliasing.FXAA);
            filaView.setDithering(com.google.android.filament.View.Dithering.NONE);

            cameraEntity = EntityManager.get().create();
            camera = engine.createCamera(cameraEntity);
            filaView.setCamera(camera);

            swapChain = engine.createSwapChain(surface);

            addLights();
            loadModel();

            playEngineSound();
            if (tvLoading != null) {
                tvLoading.setText(R.string.splash_ready);
            }
        } catch (Throwable t) {
            degrade3D();
            destroy3D();
        }
    }

    private void addLights() {
        // 主光：从左上打亮车漆与高光
        int key = EntityManager.get().create();
        new LightManager.Builder(LightManager.Type.DIRECTIONAL)
                .color(1.0f, 0.98f, 0.95f)
                .intensity(72000f)
                .direction(-0.45f, -0.75f, -0.5f)
                .castShadows(false)
                .build(engine, key);

        // 补光：反向压暗部，避免车尾死黑
        int fill = EntityManager.get().create();
        new LightManager.Builder(LightManager.Type.DIRECTIONAL)
                .color(0.72f, 0.80f, 1.0f)
                .intensity(26000f)
                .direction(0.55f, -0.25f, 0.65f)
                .castShadows(false)
                .build(engine, fill);

        lightEntities = new int[]{key, fill};
        scene.addEntities(lightEntities);

        // 环境光：抬亮暗部，避免接近纯黑的像素在输出量化时出现彩点噪纹
        try {
            com.google.android.filament.IndirectLight ambient =
                    new com.google.android.filament.IndirectLight.Builder()
                            .irradiance(1, new float[]{0.32f, 0.34f, 0.38f})
                            .build(engine);
            scene.setIndirectLight(ambient);
        } catch (Throwable t) {
            // 环境光失败不影响主流程
        }
    }

    private void loadModel() throws Exception {
        byte[] bytes = readAsset(MODEL_ASSET);
        ByteBuffer buffer = ByteBuffer.allocateDirect(bytes.length);
        buffer.put(bytes);
        buffer.flip();

        materialProvider = new UbershaderProvider(engine);
        assetLoader = new AssetLoader(engine, materialProvider, EntityManager.get());
        asset = assetLoader.createAsset(buffer);
        if (asset == null) {
            throw new IllegalStateException("glb 解析失败");
        }

        resourceLoader = new ResourceLoader(engine, true);
        // glb 引用了外部纹理 Textures/colormap.png，缺失会导致采样垃圾内存产生彩点噪纹
        for (String uri : asset.getResourceUris()) {
            try (InputStream in = getAssets().open(uri)) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] chunk = new byte[16 * 1024];
                int len;
                while ((len = in.read(chunk)) > 0) {
                    out.write(chunk, 0, len);
                }
                byte[] data = out.toByteArray();
                ByteBuffer tex = ByteBuffer.allocateDirect(data.length);
                tex.put(data);
                tex.flip();
                resourceLoader.addResourceData(uri, tex);
            } catch (Exception e) {
                Log.i("VQSplash", "纹理缺失: " + uri + " -> " + e);
            }
        }
        resourceLoader.loadResources(asset);
        asset.releaseSourceData();

        scene.addEntities(asset.getEntities());

        Box box = asset.getBoundingBox();
        float[] c = box.getCenter();
        float[] h = box.getHalfExtent();
        if (c != null) {
            center[0] = c[0];
            center[1] = c[1];
            center[2] = c[2];
        }
        float maxExtent = 0.001f;
        if (h != null) {
            maxExtent = Math.max(h[0], Math.max(h[1], h[2]));
            halfDiagXZ = (float) Math.sqrt(h[0] * h[0] + h[2] * h[2]);
            if (halfDiagXZ <= 0f) {
                halfDiagXZ = maxExtent;
            }
        }
        radius = maxExtent > 0f ? maxExtent : 1f;
    }

    private byte[] readAsset(String name) throws Exception {
        try (InputStream in = getAssets().open(name);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] chunk = new byte[16 * 1024];
            int len;
            while ((len = in.read(chunk)) > 0) {
                out.write(chunk, 0, len);
            }
            return out.toByteArray();
        }
    }

    private void startLoop() {
        if (swapChain == null || renderer == null) {
            return;
        }
        rendering = true;
        startNanos = 0L;
        Choreographer.getInstance().removeFrameCallback(this);
        Choreographer.getInstance().postFrameCallback(this);
    }

    @Override
    public void doFrame(long frameTimeNanos) {
        if (!rendering || swapChain == null || renderer == null || filaView == null) {
            return;
        }
        if (startNanos == 0L) {
            startNanos = frameTimeNanos;
        }
        try {
            float elapsed = (frameTimeNanos - startNanos) / 1_000_000_000f;
            // 起步先转半圈交代正面，再匀速环绕
            float angle = (float) (Math.PI * 0.35) + elapsed * (float) (Math.PI * 2 / REVOLUTION_SECONDS);

            int width = surfaceCar.getWidth() > 0 ? surfaceCar.getWidth() : 1080;
            int height = surfaceCar.getHeight() > 0 ? surfaceCar.getHeight() : 1920;
            float aspect = (float) width / (float) height;

            // 竖屏下水平视野远窄于垂直视野，按水平方向容纳车模最宽投影取景
            float vHalf = (float) Math.toRadians(21.0);
            float hHalf = (float) Math.atan(Math.tan(vHalf) * aspect);
            float distH = halfDiagXZ * 1.14f / (float) Math.tan(hHalf);
            float distV = radius * 1.45f / (float) Math.tan(vHalf);
            float distance = Math.max(distH, distV);

            double eyeX = center[0] + distance * Math.sin(angle);
            double eyeZ = center[2] + distance * Math.cos(angle);
            double eyeY = center[1] + radius * 0.62f;

            // 还原计划配置：按视距取紧凑深度范围，提升深度精度
            camera.setProjection(42.0, aspect,
                    Math.max(0.05f, distance - radius * 2f),
                    distance + radius * 20f, Camera.Fov.VERTICAL);
            // 视点略低于车心，让车体落在画面上半区，避开底部文案
            camera.lookAt(eyeX, eyeY, eyeZ,
                    center[0], center[1] - radius * 0.5f, center[2],
                    0.0, 1.0, 0.0);

            boolean began = renderer.beginFrame(swapChain, frameTimeNanos);
            if (began) {
                renderer.render(filaView);
                renderer.endFrame();
                emptyFrames = 0;
            } else if (++emptyFrames > 45) {
                // EGL 上下文创建失败时 beginFrame 会一直返回 false，此时画面纯黑，
                // 主动隐藏 3D 层露出渐变背景，避免启动页黑屏
                degrade3D();
                destroy3D();
                return;
            }
        } catch (Throwable ignored) {
            degrade3D();
            rendering = false;
            return;
        }
        Choreographer.getInstance().postFrameCallback(this);
    }

    private boolean supportsGles3() {
        try {
            ActivityManager am = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
            ConfigurationInfo info = am == null ? null : am.getDeviceConfigurationInfo();
            return info != null && info.reqGlEsVersion >= 0x30000;
        } catch (Throwable t) {
            return false;
        }
    }

    /** 隐藏 3D 层，露出渐变底与品牌文案 */
    private void degrade3D() {
        if (surfaceCar != null) {
            surfaceCar.setVisibility(View.GONE);
        }
        if (loadingRow != null) {
            loadingRow.setVisibility(ViewGroup.GONE);
        }
    }

    private void destroySwapChain() {
        if (swapChain != null && engine != null) {
            try {
                engine.destroySwapChain(swapChain);
            } catch (Throwable ignored) {
                // 忽略
            }
        }
        swapChain = null;
    }

    private void destroy3D() {
        rendering = false;
        Choreographer.getInstance().removeFrameCallback(this);
        destroySwapChain();
        try {
            if (resourceLoader != null) {
                resourceLoader.destroy();
            }
            if (assetLoader != null && asset != null) {
                assetLoader.destroyAsset(asset);
            }
            if (assetLoader != null) {
                assetLoader.destroy();
            }
            if (materialProvider != null) {
                materialProvider.destroy();
            }
        } catch (Throwable ignored) {
            // 忽略
        }
        try {
            if (engine != null) {
                if (cameraEntity != 0) {
                    engine.destroyCameraComponent(cameraEntity);
                }
                if (filaView != null) {
                    engine.destroyView(filaView);
                }
                if (scene != null) {
                    engine.destroyScene(scene);
                }
                if (renderer != null) {
                    engine.destroyRenderer(renderer);
                }
                engine.destroy();
            }
        } catch (Throwable ignored) {
            // 忽略
        }
        engine = null;
        renderer = null;
        scene = null;
        filaView = null;
        camera = null;
        asset = null;
        resourceLoader = null;
        assetLoader = null;
        materialProvider = null;
    }

    // ---------------- 生命周期 ----------------

    @Override
    protected void onPause() {
        super.onPause();
        rendering = false;
        Choreographer.getInstance().removeFrameCallback(this);
        releaseEngineSound();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
        releaseEngineSound();
        destroy3D();
    }

    private void goNext() {
        if (navigated || isFinishing()) {
            return;
        }
        navigated = true;
        boolean loggedIn = AppPrefs.isLoggedIn(this);
        startActivity(new Intent(this, loggedIn ? MainActivity.class : LoginActivity.class));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }
}
