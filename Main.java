import javafx.application.Application;
import javafx.scene.*;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import javafx.scene.transform.Rotate;
import javafx.stage.Stage;


public class Main extends Application {

    private double anchorX, anchorY;
    private double anchorAngleX = -30;
    private double anchorAngleY = -30;
    private final Rotate rotateX = new Rotate(anchorAngleX, Rotate.X_AXIS);
    private final Rotate rotateY = new Rotate(anchorAngleY, Rotate.Y_AXIS);

    private final int SIZE = 3;
    private Group[][][] miniCubes = new Group[SIZE][SIZE][SIZE];
    private double cubeSize = 80;
    private double spacing = 2;
    private double stickerSize = cubeSize - 6;

    @Override
    public void start(Stage stage) {

        Group cubeGroup = new Group();

        // Create mini-cubes
        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                for (int z = 0; z < SIZE; z++) {
                    Group miniCube = createMiniCube(x, y, z);
                    miniCubes[x][y][z] = miniCube;
                    cubeGroup.getChildren().add(miniCube);
                }
            }
        }

        cubeGroup.getTransforms().addAll(rotateX, rotateY);

        Scene scene = new Scene(cubeGroup, 1000, 800, true);
        scene.setFill(Color.GRAY);

        PerspectiveCamera camera = new PerspectiveCamera(true);
        camera.setTranslateZ(-900);
        camera.setNearClip(0.1);
        camera.setFarClip(3000);
        scene.setCamera(camera);

        // Mouse drag rotation
        scene.setOnMousePressed((MouseEvent event) -> {
            anchorX = event.getSceneX();
            anchorY = event.getSceneY();
            anchorAngleX = rotateX.getAngle();
            anchorAngleY = rotateY.getAngle();
        });

        scene.setOnMouseDragged((MouseEvent event) -> {
            rotateX.setAngle(anchorAngleX - (anchorY - event.getSceneY()));
            rotateY.setAngle(anchorAngleY + (anchorX - event.getSceneX()));
        });

        // Key listener for layer rotation
        scene.addEventHandler(KeyEvent.KEY_PRESSED, e -> {
            System.out.println("Key pressed: " + e.getCode());
            switch (e.getCode()) {
                case Q -> rotateLayerX(0, true);   // Left CW
                case W -> rotateLayerX(0, false);  // Left CCW
                case E -> rotateLayerX(2, true);   // Right CW
                case R -> rotateLayerX(2, false);  // Right CCW
                case A -> rotateLayerY(0, true);   // Bottom CW
                case S -> rotateLayerY(0, false);  // Bottom CCW
                case Z -> rotateLayerY(2, true);   // Top CW
                case X -> rotateLayerY(2, false);  // Top CCW
                case D -> rotateLayerZ(0, true);   // Back CW
                case F -> rotateLayerZ(0, false);  // Back CCW
                case C -> rotateLayerZ(2, true);   // Front CW
                case V -> rotateLayerZ(2, false);  // Front CCW
            }
        });

        stage.setTitle("Functional 3x3x3 Rubik's Cube");
        stage.setScene(scene);
        stage.show();
    }

    // Create a mini-cube with stickers on all 6 faces
    private Group createMiniCube(int x, int y, int z) {
        Group miniCube = new Group();
        Box body = new Box(cubeSize, cubeSize, cubeSize);
        body.setMaterial(new PhongMaterial(Color.BLACK));
        miniCube.getChildren().add(body);

        // Stickers
        Color WHITE = Color.WHITE;
        Color YELLOW = Color.YELLOW;
        Color RED = Color.RED;
        Color ORANGE = Color.ORANGE;
        Color BLUE = Color.BLUE;
        Color GREEN = Color.GREEN;

        miniCube.getChildren().add(createSticker(stickerSize, RED, -cubeSize / 2, false, false));    // left
        miniCube.getChildren().add(createSticker(stickerSize, ORANGE, cubeSize / 2, false, false));  // right
        miniCube.getChildren().add(createSticker(stickerSize, WHITE, -cubeSize / 2, true, false));   // bottom
        miniCube.getChildren().add(createSticker(stickerSize, YELLOW, cubeSize / 2, true, false));   // top
        miniCube.getChildren().add(createSticker(stickerSize, GREEN, -cubeSize / 2, false, true));   // back
        miniCube.getChildren().add(createSticker(stickerSize, BLUE, cubeSize / 2, false, true));     // front

        // Position mini-cube
        miniCube.setTranslateX((x - 1) * (cubeSize + spacing));
        miniCube.setTranslateY((y - 1) * (cubeSize + spacing));
        miniCube.setTranslateZ((z - 1) * (cubeSize + spacing));

        return miniCube;
    }

    // Sticker helper
    private Box createSticker(double size, Color color, double translate, boolean horizontal, boolean depth) {
        Box sticker;
        if (horizontal) sticker = new Box(size, 2, size);
        else if (depth) sticker = new Box(size, size, 2);
        else sticker = new Box(2, size, size);
        sticker.setMaterial(new PhongMaterial(color));
        if (horizontal) sticker.setTranslateY(translate);
        else if (depth) sticker.setTranslateZ(translate);
        else sticker.setTranslateX(translate);
        return sticker;
    }

    // Rotate a layer along X-axis
    private void rotateLayerX(int layer, boolean clockwise) {
        Group[][] temp = new Group[SIZE][SIZE];
        for (int y = 0; y < SIZE; y++)
            for (int z = 0; z < SIZE; z++)
                temp[y][z] = miniCubes[layer][y][z];

        for (int y = 0; y < SIZE; y++)
            for (int z = 0; z < SIZE; z++)
                miniCubes[layer][y][z].getTransforms().add(new Rotate(clockwise ? 90 : -90, Rotate.X_AXIS));

        for (int y = 0; y < SIZE; y++)
            for (int z = 0; z < SIZE; z++)
                miniCubes[layer][y][z] = clockwise ? temp[SIZE - 1 - z][y] : temp[z][SIZE - 1 - y];
    }

    // Rotate a layer along Y-axis
    private void rotateLayerY(int layer, boolean clockwise) {
        Group[][] temp = new Group[SIZE][SIZE];
        for (int x = 0; x < SIZE; x++)
            for (int z = 0; z < SIZE; z++)
                temp[x][z] = miniCubes[x][layer][z];

        for (int x = 0; x < SIZE; x++)
            for (int z = 0; z < SIZE; z++)
                miniCubes[x][layer][z].getTransforms().add(new Rotate(clockwise ? 90 : -90, Rotate.Y_AXIS));

        for (int x = 0; x < SIZE; x++)
            for (int z = 0; z < SIZE; z++)
                miniCubes[x][layer][z] = clockwise ? temp[SIZE - 1 - z][x] : temp[z][SIZE - 1 - x];
    }

    // Rotate a layer along Z-axis
    private void rotateLayerZ(int layer, boolean clockwise) {
        Group[][] temp = new Group[SIZE][SIZE];
        for (int x = 0; x < SIZE; x++)
            for (int y = 0; y < SIZE; y++)
                temp[x][y] = miniCubes[x][y][layer];

        for (int x = 0; x < SIZE; x++)
            for (int y = 0; y < SIZE; y++)
                miniCubes[x][y][layer].getTransforms().add(new Rotate(clockwise ? 90 : -90, Rotate.Z_AXIS));

        for (int x = 0; x < SIZE; x++)
            for (int y = 0; y < SIZE; y++)
                miniCubes[x][y][layer] = clockwise ? temp[SIZE - 1 - y][x] : temp[y][SIZE - 1 - x];
    }

    public static void main(String[] args) {
        launch(args);
    }
}
