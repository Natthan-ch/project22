package se233.project2.view;

import javafx.animation.*;
import javafx.geometry.Pos;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.util.Duration;
import se233.project2.utils.Constants;

/**
 * Stage transition screen with Contra-style effects
 */
public class StageTransitionView extends StackPane {
    private Rectangle overlay;
    private VBox contentBox;
    private Text stageText;
    private Text readyText;
    private Timeline animation;
    private Runnable onFinished;

    public StageTransitionView() {
        // สร้าง overlay พื้นหลังดำเต็มจอ
        overlay = new Rectangle(Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);
        overlay.setFill(Color.BLACK);
        overlay.setOpacity(0);

        // สร้าง content box
        contentBox = new VBox(30);
        contentBox.setAlignment(Pos.CENTER);
        contentBox.setOpacity(0);

        // สร้างข้อความ STAGE
        stageText = new Text();
        stageText.setFont(Font.font("Impact", FontWeight.BOLD, 72));
        stageText.setFill(Color.YELLOW);
        stageText.setStroke(Color.RED);
        stageText.setStrokeWidth(3);

        // เพิ่มเงา
        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.RED);
        shadow.setRadius(20);
        shadow.setSpread(0.5);
        stageText.setEffect(shadow);

        // สร้างข้อความ READY
        readyText = new Text("READY!");
        readyText.setFont(Font.font("Impact", FontWeight.BOLD, 48));
        readyText.setFill(Color.WHITE);
        readyText.setStroke(Color.CYAN);
        readyText.setStrokeWidth(2);
        readyText.setOpacity(0);

        DropShadow readyShadow = new DropShadow();
        readyShadow.setColor(Color.CYAN);
        readyShadow.setRadius(15);
        readyShadow.setSpread(0.3);
        readyText.setEffect(readyShadow);

        contentBox.getChildren().addAll(stageText, readyText);

        getChildren().addAll(overlay, contentBox);

        // ตั้งค่าให้เต็มจอ
        setPrefSize(Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);
        setMaxSize(Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);
        setMinSize(Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);

        setPickOnBounds(true);
        setMouseTransparent(false);
    }

    /**
     * แสดง transition สำหรับ stage ที่กำหนด
     * @param stageNumber หมายเลขด่าน (1-3)
     * @param totalStages จำนวนด่านทั้งหมด
     * @param onFinished callback เมื่อ animation จบ
     */
    public void show(int stageNumber, int totalStages, Runnable onFinished) {
        this.onFinished = onFinished;

        // กำหนดข้อความตามด่าน
        if (stageNumber < totalStages) {
            stageText.setText("NEXT BOSS");
        } else {
            stageText.setText("LAST BOSS");
            // เปลี่ยนสีสำหรับ boss สุดท้าย
            stageText.setFill(Color.RED);
            stageText.setStroke(Color.DARKRED);
            DropShadow shadow = new DropShadow();
            shadow.setColor(Color.DARKRED);
            shadow.setRadius(25);
            shadow.setSpread(0.6);
            stageText.setEffect(shadow);
        }

        // รีเซ็ตค่าเริ่มต้น
        overlay.setOpacity(0);
        contentBox.setOpacity(0);
        contentBox.setScaleX(0.5);
        contentBox.setScaleY(0.5);
        readyText.setOpacity(0);
        readyText.setScaleX(0.5);
        readyText.setScaleY(0.5);

        setVisible(true);
        toFront();

        createAnimation();
        animation.play();
    }

    /**
     * สร้าง animation แบบ Contra
     */
    private void createAnimation() {
        animation = new Timeline();

        // Phase 1: Fade in overlay (0-0.3s)
        KeyFrame kf1 = new KeyFrame(Duration.ZERO,
                new KeyValue(overlay.opacityProperty(), 0, Interpolator.EASE_IN)
        );
        KeyFrame kf2 = new KeyFrame(Duration.seconds(0.3),
                new KeyValue(overlay.opacityProperty(), 0.9, Interpolator.EASE_IN)
        );

        // Phase 2: Stage text zoom in (0.3-0.8s)
        KeyFrame kf3 = new KeyFrame(Duration.seconds(0.3),
                new KeyValue(contentBox.opacityProperty(), 0, Interpolator.EASE_OUT),
                new KeyValue(contentBox.scaleXProperty(), 0.5, Interpolator.EASE_OUT),
                new KeyValue(contentBox.scaleYProperty(), 0.5, Interpolator.EASE_OUT)
        );
        KeyFrame kf4 = new KeyFrame(Duration.seconds(0.8),
                new KeyValue(contentBox.opacityProperty(), 1, Interpolator.EASE_OUT),
                new KeyValue(contentBox.scaleXProperty(), 1.2, Interpolator.EASE_OUT),
                new KeyValue(contentBox.scaleYProperty(), 1.2, Interpolator.EASE_OUT)
        );

        // Phase 3: Stage text settle (0.8-1.0s)
        KeyFrame kf5 = new KeyFrame(Duration.seconds(1.0),
                new KeyValue(contentBox.scaleXProperty(), 1.0, Interpolator.EASE_IN),
                new KeyValue(contentBox.scaleYProperty(), 1.0, Interpolator.EASE_IN)
        );

        // Phase 4: Ready text pop in (1.2-1.5s)
        KeyFrame kf6 = new KeyFrame(Duration.seconds(1.2),
                new KeyValue(readyText.opacityProperty(), 0, Interpolator.EASE_OUT),
                new KeyValue(readyText.scaleXProperty(), 0.5, Interpolator.EASE_OUT),
                new KeyValue(readyText.scaleYProperty(), 0.5, Interpolator.EASE_OUT)
        );
        KeyFrame kf7 = new KeyFrame(Duration.seconds(1.5),
                new KeyValue(readyText.opacityProperty(), 1, Interpolator.EASE_OUT),
                new KeyValue(readyText.scaleXProperty(), 1.3, Interpolator.EASE_OUT),
                new KeyValue(readyText.scaleYProperty(), 1.3, Interpolator.EASE_OUT)
        );

        // Phase 5: Ready text settle (1.5-1.7s)
        KeyFrame kf8 = new KeyFrame(Duration.seconds(1.7),
                new KeyValue(readyText.scaleXProperty(), 1.0, Interpolator.EASE_IN),
                new KeyValue(readyText.scaleYProperty(), 1.0, Interpolator.EASE_IN)
        );

        // Phase 6: Fade out everything (2.2-2.7s)
        KeyFrame kf9 = new KeyFrame(Duration.seconds(2.2),
                new KeyValue(overlay.opacityProperty(), 0.9),
                new KeyValue(contentBox.opacityProperty(), 1)
        );
        KeyFrame kf10 = new KeyFrame(Duration.seconds(2.7),
                new KeyValue(overlay.opacityProperty(), 0, Interpolator.EASE_OUT),
                new KeyValue(contentBox.opacityProperty(), 0, Interpolator.EASE_OUT)
        );

        animation.getKeyFrames().addAll(kf1, kf2, kf3, kf4, kf5, kf6, kf7, kf8, kf9, kf10);

        // เมื่อจบ animation
        animation.setOnFinished(e -> {
            setVisible(false);
            if (onFinished != null) {
                onFinished.run();
            }
        });

        // เพิ่มเอฟเฟกต์กระพริบของข้อความ
        addBlinkEffect();
    }

    /**
     * เพิ่มเอฟเฟกต์กระพริบแบบ retro
     */
    private void addBlinkEffect() {
        Timeline blink = new Timeline(
                new KeyFrame(Duration.seconds(0.1), e -> {
                    Color currentStroke = (Color) stageText.getStroke();
                    if (currentStroke.equals(Color.RED)) {
                        stageText.setStroke(Color.ORANGE);
                    } else if (currentStroke.equals(Color.DARKRED)) {
                        stageText.setStroke(Color.RED);
                    } else {
                        stageText.setStroke(currentStroke.equals(Color.ORANGE) ? Color.RED : Color.DARKRED);
                    }
                })
        );
        blink.setCycleCount(8); // กระพริบ 8 ครั้ง

        // เริ่มกระพริบหลังจาก stage text ปรากฏ
        PauseTransition delay = new PauseTransition(Duration.seconds(0.8));
        delay.setOnFinished(e -> blink.play());
        delay.play();
    }

    /**
     * หยุด animation ทันที
     */
    public void hide() {
        if (animation != null) {
            animation.stop();
        }
        setVisible(false);
    }

    /**
     * ตรวจสอบว่ากำลังแสดง transition อยู่หรือไม่
     */
    public boolean isShowing() {
        return isVisible();
    }
}