package dev.msky.example;

import com.badlogic.gdx.ApplicationAdapter;
import dev.msky.pixelui.media.MediaManager;
import dev.msky.pixelui.theme.Theme8x8;
import dev.msky.pixelui.utils.Tools;
import dev.msky.pixelui.utils.concurrency.UpdateTimer;
import dev.msky.pixelui.utils.transitions.TransitionManager;
import dev.msky.pixelui.engine.UIEngine;
import dev.msky.example.ui.ExampleUIEngineAdapter;
import dev.msky.example.ui.media.ExampleBaseMedia;
import dev.msky.pixelui.utils.transitions.basic.ZoomInTransition;

public class ExampleMain extends ApplicationAdapter {
    enum STATE {
        RUN, TRANSITION
    }

    private STATE state;
    private TransitionManager transitionManager;
    private MediaManager mediaManager;
    private UIEngine<ExampleUIEngineAdapter> uiEngine;
    private UIEngine<ExampleUIEngineAdapter> uiEngine_transition;
    private long timer_debug_info;
    private UpdateTimer updateTimer;
    private Theme8x8 theme8x8 = new Theme8x8();

    public ExampleMain() {
    }

    @Override
    public void resize(int width, int height) {
        if (this.uiEngine != null) this.uiEngine.resize(width, height);
    }


    @Override
    public void create() {

        this.updateTimer = new UpdateTimer(ExampleMainConstants.UPDATE_RATE);
        this.transitionManager = null;
        // Load Assets
        System.out.println("Loading Assets");


        this.mediaManager = new MediaManager();
        this.mediaManager.prepareCMedia(theme8x8.cMedia());
        this.mediaManager.prepareCMedia(ExampleBaseMedia.ALL);
        this.mediaManager.loadAssets();
        System.out.println("Done.");

        // Input/Render
        System.out.println("Starting UI");

        this.uiEngine = new UIEngine<>(
                new ExampleUIEngineAdapter(),
                this.mediaManager, theme8x8, ExampleMainConstants.INTERNAL_RESOLUTION_WIDTH, ExampleMainConstants.INTERNAL_RESOLUTION_HEIGHT,
                ExampleMainConstants.viewportMode,true);
        System.out.println("Done.");

        this.state = STATE.RUN;

    }


    @Override
    public void render() {
        switch (state) {

            case RUN -> {

                if (updateTimer.shouldUpdate()) {
                    this.uiEngine.update();
                }

                this.uiEngine.render();

                // Check for transition + Reset
                if (this.uiEngine.getAdapter().isResetPressed()) {
                    this.uiEngine_transition = new UIEngine<>(
                            new ExampleUIEngineAdapter(),
                            this.mediaManager, theme8x8, ExampleMainConstants.INTERNAL_RESOLUTION_WIDTH, ExampleMainConstants.INTERNAL_RESOLUTION_HEIGHT,
                            ExampleMainConstants.viewportMode);
                    this.uiEngine_transition.update();
                    this.transitionManager = new TransitionManager(this.uiEngine, this.uiEngine_transition, new ZoomInTransition());
                    this.transitionManager.render();
                    state = STATE.TRANSITION;
                    return;
                }


            }
            case TRANSITION -> {
                if (updateTimer.shouldUpdate()) {
                    boolean finished = this.transitionManager.update();
                    if (finished) {
                        this.transitionManager.dispose();
                        this.transitionManager = null;
                        // Replace with new UIEngine after Reset
                        this.uiEngine.dispose();
                        this.uiEngine = this.uiEngine_transition;
                        this.uiEngine_transition = null;
                        this.state = STATE.RUN;
                        return;
                    }
                }
                transitionManager.render();
            }
        }

        // Debug Output
        if (System.currentTimeMillis() - timer_debug_info > 1000) {
            System.out.println(Tools.Text.benchmark());
            timer_debug_info = System.currentTimeMillis();
        }


    }

    @Override
    public void dispose() {
        System.out.println("Shutting down...");
        this.shutdownEngine();
        System.out.println("Done.");
    }

    private void shutdownEngine() {
        if (this.transitionManager != null) {
            this.transitionManager.dispose();
            this.transitionManager = null;
        }
        if (this.uiEngine_transition != null) {
            this.uiEngine_transition.dispose();
            this.uiEngine_transition = null;
        }
        if (this.uiEngine != null) {
            this.uiEngine.dispose();
            this.uiEngine = null;
        }
        if (this.mediaManager != null) {
            this.mediaManager.dispose();
            this.mediaManager = null;
        }
    }


}
