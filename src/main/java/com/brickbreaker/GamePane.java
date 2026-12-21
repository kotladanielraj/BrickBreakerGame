package com.example.brickbreaker;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.geometry.VPos;

public class GamePane extends Pane {

    // =================================
    // 1. GAME WINDOW
    // =================================

    private final int WIDTH = 800;
    private final int HEIGHT = 600;

    private Canvas canvas;
    private GraphicsContext gc;


    // =================================
    // 2. BALL VARIABLES
    // =================================

    private double ballX = 400;
    private double ballY = 520;

    private double ballSpeedX = 4;
    private double ballSpeedY = -4;

    private final double BALL_RADIUS = 10;


    // =================================
    // 3. PADDLE VARIABLES
    // =================================

    private double paddleX = 340;
    private final double paddleY = 550;

    private final double PADDLE_WIDTH = 120;
    private final double PADDLE_HEIGHT = 15;

    private final double PADDLE_SPEED = 7;


    // =================================
    // 4. KEYBOARD VARIABLES
    // =================================

    private boolean moveLeft = false;
    private boolean moveRight = false;


    // =================================
    // 5. GAME STATUS
    // =================================

    private int score = 0;
    private int lives = 3;

    private boolean gameStarted = false;
    private boolean gameOver = false;
    private boolean gameWon = false;


    // =================================
    // 6. BRICK VARIABLES
    // =================================

    private final int ROWS = 5;
    private final int COLS = 10;

    private final double BRICK_WIDTH = 70;
    private final double BRICK_HEIGHT = 22;

    private final double BRICK_GAP = 8;

    private boolean[][] bricks = new boolean[ROWS][COLS];


    // =================================
    // 7. CONSTRUCTOR
    // =================================

    public GamePane() {

        canvas = new Canvas(WIDTH, HEIGHT);

        gc = canvas.getGraphicsContext2D();

        getChildren().add(canvas);

        createBricks();

        setFocusTraversable(true);


        // KEYBOARD PRESSED

        setOnKeyPressed(event -> {

            KeyCode key = event.getCode();

            if (key == KeyCode.LEFT || key == KeyCode.A) {

                moveLeft = true;

            }

            if (key == KeyCode.RIGHT || key == KeyCode.D) {

                moveRight = true;

            }

            if (key == KeyCode.SPACE) {

                if (gameOver || gameWon) {

                    restartGame();

                } else {

                    gameStarted = true;

                }

            }

            if (key == KeyCode.R) {

                restartGame();

            }

        });


        // KEYBOARD RELEASED

        setOnKeyReleased(event -> {

            KeyCode key = event.getCode();

            if (key == KeyCode.LEFT || key == KeyCode.A) {

                moveLeft = false;

            }

            if (key == KeyCode.RIGHT || key == KeyCode.D) {

                moveRight = false;

            }

        });


        // GAME LOOP

        AnimationTimer timer = new AnimationTimer() {

            @Override
            public void handle(long now) {

                update();

                draw();

            }

        };

        timer.start();

    }


    // =================================
    // 8. CREATE BRICKS
    // =================================

    private void createBricks() {

        for (int row = 0; row < ROWS; row++) {

            for (int col = 0; col < COLS; col++) {

                bricks[row][col] = true;

            }

        }

    }


    // =================================
    // 9. PADDLE MOVEMENT
    // =================================

    private void updatePaddle() {

        if (moveLeft) {

            paddleX -= PADDLE_SPEED;

        }

        if (moveRight) {

            paddleX += PADDLE_SPEED;

        }

        // Prevent paddle from leaving left side

        if (paddleX < 0) {

            paddleX = 0;

        }

        // Prevent paddle from leaving right side

        if (paddleX + PADDLE_WIDTH > WIDTH) {

            paddleX = WIDTH - PADDLE_WIDTH;

        }

    }


    // =================================
    // 10. BALL MOVEMENT
    // =================================

    private void updateBall() {

        if (!gameStarted || gameOver || gameWon) {

            return;

        }

        ballX += ballSpeedX;

        ballY += ballSpeedY;


        // LEFT WALL COLLISION

        if (ballX - BALL_RADIUS <= 0) {

            ballSpeedX = Math.abs(ballSpeedX);

        }


        // RIGHT WALL COLLISION

        if (ballX + BALL_RADIUS >= WIDTH) {

            ballSpeedX = -Math.abs(ballSpeedX);

        }


        // TOP WALL COLLISION

        if (ballY - BALL_RADIUS <= 0) {

            ballSpeedY = Math.abs(ballSpeedY);

        }


        // BOTTOM WALL COLLISION

        if (ballY - BALL_RADIUS > HEIGHT) {

            lives--;

            if (lives <= 0) {

                gameOver = true;

            } else {

                resetBall();

            }

        }

    }


    // =================================
    // 11. PADDLE COLLISION
    // =================================

    private void checkPaddleCollision() {

        boolean ballIsFalling = ballSpeedY > 0;

        boolean horizontalCollision =

                ballX + BALL_RADIUS >= paddleX &&

                ballX - BALL_RADIUS <= paddleX + PADDLE_WIDTH;


        boolean verticalCollision =

                ballY + BALL_RADIUS >= paddleY &&

                ballY - BALL_RADIUS <= paddleY + PADDLE_HEIGHT;


        if (ballIsFalling && horizontalCollision && verticalCollision) {

            ballSpeedY = -Math.abs(ballSpeedY);

            double paddleCenter = paddleX + PADDLE_WIDTH / 2;

            double difference = ballX - paddleCenter;

            ballSpeedX = difference / 12;

            ballY = paddleY - BALL_RADIUS;

        }

    }


    // =================================
    // 12. BRICK COLLISION
    // =================================

    private void checkBrickCollision() {

        for (int row = 0; row < ROWS; row++) {

            for (int col = 0; col < COLS; col++) {

                if (!bricks[row][col]) {

                    continue;

                }

                double brickX =

                        35 + col * (BRICK_WIDTH + BRICK_GAP);


                double brickY =

                        60 + row * (BRICK_HEIGHT + BRICK_GAP);


                boolean collision =

                        ballX + BALL_RADIUS >= brickX &&

                        ballX - BALL_RADIUS <= brickX + BRICK_WIDTH &&

                        ballY + BALL_RADIUS >= brickY &&

                        ballY - BALL_RADIUS <= brickY + BRICK_HEIGHT;


                if (collision) {

                    bricks[row][col] = false;

                    score += 10;


                    // Reverse ball direction

                    ballSpeedY = -ballSpeedY;


                    if (allBricksDestroyed()) {

                        gameWon = true;

                    }

                    return;

                }

            }

        }

    }


    // =================================
    // 13. CHECK ALL BRICKS DESTROYED
    // =================================

    private boolean allBricksDestroyed() {

        for (int row = 0; row < ROWS; row++) {

            for (int col = 0; col < COLS; col++) {

                if (bricks[row][col]) {

                    return false;

                }

            }

        }

        return true;

    }


    // =================================
    // 14. RESET BALL
    // =================================

    private void resetBall() {

        ballX = 400;

        ballY = 520;

        ballSpeedX = 4;

        ballSpeedY = -4;

        paddleX = 340;

        gameStarted = false;

    }


    // =================================
    // 15. UPDATE GAME
    // =================================

    private void update() {

        if (gameOver || gameWon) {

            return;

        }

        updatePaddle();

        updateBall();

        checkPaddleCollision();

        checkBrickCollision();

    }


    // =================================
    // 16. DRAW GAME
    // =================================

    private void draw() {

        // BACKGROUND

        gc.setFill(Color.rgb(15, 20, 40));

        gc.fillRect(0, 0, WIDTH, HEIGHT);


        // BRICK COLORS

        Color[] colors = {

                Color.CORAL,

                Color.ORANGE,

                Color.YELLOW,

                Color.LIMEGREEN,

                Color.DEEPSKYBLUE

        };


        // DRAW BRICKS

        for (int row = 0; row < ROWS; row++) {

            for (int col = 0; col < COLS; col++) {

                if (bricks[row][col]) {

                    double x =

                            35 + col * (BRICK_WIDTH + BRICK_GAP);


                    double y =

                            60 + row * (BRICK_HEIGHT + BRICK_GAP);


                    gc.setFill(colors[row]);

                    gc.fillRoundRect(

                            x,

                            y,

                            BRICK_WIDTH,

                            BRICK_HEIGHT,

                            8,

                            8

                    );

                }

            }

        }


        // DRAW PADDLE

        gc.setFill(Color.WHITE);

        gc.fillRoundRect(

                paddleX,

                paddleY,

                PADDLE_WIDTH,

                PADDLE_HEIGHT,

                10,

                10

        );


        // DRAW BALL

        gc.setFill(Color.YELLOW);

        gc.fillOval(

                ballX - BALL_RADIUS,

                ballY - BALL_RADIUS,

                BALL_RADIUS * 2,

                BALL_RADIUS * 2

        );


        // DISPLAY SCORE

        gc.setFill(Color.WHITE);

        gc.setFont(Font.font("Arial", 20));

        gc.setTextAlign(TextAlignment.LEFT);

        gc.setTextBaseline(VPos.BASELINE);

        gc.fillText("Score: " + score, 30, 35);

        gc.fillText("Lives: " + lives, 680, 35);


        // START MESSAGE

        if (!gameStarted && !gameOver && !gameWon) {

            gc.setTextAlign(TextAlignment.CENTER);

            gc.setFont(Font.font("Arial", 25));

            gc.fillText(

                    "PRESS SPACE TO START",

                    WIDTH / 2,

                    400

            );

        }


        // GAME OVER SCREEN

        if (gameOver) {

            gc.setTextAlign(TextAlignment.CENTER);

            gc.setFont(Font.font("Arial", 40));

            gc.setFill(Color.RED);

            gc.fillText(

                    "GAME OVER",

                    WIDTH / 2,

                    300

            );

            gc.setFont(Font.font("Arial", 20));

            gc.setFill(Color.WHITE);

            gc.fillText(

                    "Press R to Restart",

                    WIDTH / 2,

                    350

            );

        }


        // WINNING SCREEN

        if (gameWon) {

            gc.setTextAlign(TextAlignment.CENTER);

            gc.setFont(Font.font("Arial", 40));

            gc.setFill(Color.LIMEGREEN);

            gc.fillText(

                    "YOU WON!",

                    WIDTH / 2,

                    300

            );

            gc.setFont(Font.font("Arial", 20));

            gc.setFill(Color.WHITE);

            gc.fillText(

                    "Press R to Restart",

                    WIDTH / 2,

                    350

            );

        }

    }


    // =================================
    // 17. RESTART GAME
    // =================================

    private void restartGame() {

        score = 0;

        lives = 3;

        gameOver = false;

        gameWon = false;

        gameStarted = false;

        bricks = new boolean[ROWS][COLS];

        createBricks();

        resetBall();

    }

}