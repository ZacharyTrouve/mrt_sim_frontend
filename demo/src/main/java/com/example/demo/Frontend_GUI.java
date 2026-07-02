package com.example.demo;

import com.example.demo.canvasmodules.*;
import javafx.application.Application;
import javafx.geometry.VPos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import tools.jackson.core.TreeNode;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.JsonNodeFactory;
import tools.jackson.databind.node.ObjectNode;

import java.io.*;
import java.util.*;

public class Frontend_GUI extends Application {
    public static final int w = 720, h = 700, margin = 2;
    private static final Hashtable<String, CanvasModule> json_entries = new Hashtable<>();
    private final Canvas c = new Canvas(w, h);
    private final GraphicsContext gc = c.getGraphicsContext2D();
    public final HashSet<KeyCode> pressed_keys = new HashSet<>();
    private final CanvasModuleManager cmm = new CanvasModuleManager(gc, 0, 0, pressed_keys);
    public static final Font smallFont = new Font("System Regular", 13.0), mediumFont = new Font("System Regular", 20.0), largeFont = new Font("System Regular", 24.0);
    public static final String slash = System.getProperty("file.separator");
    public static final Color BACKGROUND_COLOR = Color.color(0.9, 0.9, 0.9);

    private String filename = null;

    @Override
    public void start(Stage stage) {
        BorderPane root = new BorderPane(c);
        Scene scene = new Scene(root);
        stage.setTitle("Steady-Unsteady Simulator Frontend");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();

        scene.setOnKeyPressed(e -> {
                cmm.onKeyPressed(e);
                pressed_keys.add(e.getCode());
        });
        scene.setOnKeyReleased(e -> pressed_keys.remove(e.getCode()));
        c.setOnMouseMoved(cmm::onMouseMoved);
        c.setOnMousePressed(cmm::onMousePressed);
        c.setOnMouseReleased(cmm::onMouseReleased);
        gc.setTextBaseline(VPos.CENTER);
//        gc.setFont(new Font("System Regular", 15.0));


        prepare_elements();


        base_draw();
        top_tabs[0].trigger();
    }

    public void base_draw() {
        gc.setFill(Color.DARKGRAY);
        gc.fillRect(0, 0, this.w, this.h);
        gc.setFill(BACKGROUND_COLOR);
        gc.fillRect(margin, margin, this.w - 2 * margin, this.h - 2 * margin);

        cmm.drawIfVisible();
    }

    public static ArrayList<String> readFile (String path) {
        ArrayList<String> tbr = new ArrayList<>();
        try {
//            System.out.println(Frontend_GUI.class.getResource("/configuration/windows.txt"));
//            BufferedReader r = new BufferedReader(new FileReader(Frontend_GUI.class.getResource(slash + path).getPath()));
            BufferedReader r = new BufferedReader(new FileReader(path));
            String cur = r.readLine();
            while (cur != null) {
                cur = cur.trim();
                if (!cur.startsWith("//") && !cur.isEmpty()) tbr.add(cur);
                cur = r.readLine();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return tbr;
    }

    private CanvasButton[] top_tabs;
    private static final double top_row_h = 45, second_row_h = 35;
    public void prepare_elements () {
        final int EXTRA_BUTTONS = 4; //BUGHELP LOAD SAVE RUN
        final ArrayList<String> top_level_config = readFile(configuration_path + slash + "windows.txt");
        final String[][] subwindows = new String[top_level_config.size()][];
        top_tabs = new CanvasButton[subwindows.length + EXTRA_BUTTONS];
        final CanvasModuleManager[] top_managers = new CanvasModuleManager[subwindows.length];
        for (int i = 0; i < top_level_config.size(); i++) {
            String[] split = top_level_config.get(i).split(",");
            subwindows[i] = new String[split.length - 1];
            System.arraycopy(split, 1, subwindows[i], 0, split.length - 1);

            top_tabs[i] = new CanvasButton(100, top_row_h, split[0], null, mediumFont);
            top_managers[i] = new CanvasModuleManager(gc, margin, top_row_h + margin, pressed_keys);
        }

        top_tabs[top_tabs.length - 1] = new CanvasButton(100, top_row_h, "Run", null, mediumFont);
        top_tabs[top_tabs.length - 2] = new CanvasButton(100, top_row_h, "Save", null, mediumFont);
        top_tabs[top_tabs.length - 3] = new CanvasButton(100, top_row_h, "Load", null, mediumFont);
        top_tabs[top_tabs.length - 4] = new CanvasButton(100, top_row_h, "Bug Help", null, mediumFont);


        double sum_all_prev_widths = 0;
        for (int i = 0; i < top_managers.length; i++) {
            cmm.addModule(top_tabs[i],2 * margin + sum_all_prev_widths,2 * margin);
            sum_all_prev_widths += top_tabs[i].w + margin;
//            if (i >= top_managers.length) continue; //add the buttons, then also the managers if they have one
            final int finalI = i;
            top_tabs[i].action = () -> {
                for (int J = 0; J < top_managers.length; J++) top_managers[J].setVisible(finalI == J);
//                base_draw();
            };
            cmm.addModule(top_managers[i], -1, -1);
        }

        CanvasModuleManager cmm2 = new CanvasModuleManager(gc, 0, 0, pressed_keys);
        cmm.addModule(cmm2, 0, 0);
        CanvasButton.exceptions.add(cmm2);

        for (int i = 0; i < EXTRA_BUTTONS; i++) {
            cmm2.addModule(top_tabs[i + top_managers.length],2 * margin + sum_all_prev_widths,2 * margin);
            sum_all_prev_widths += top_tabs[i + top_managers.length].w + margin;
        }


        top_tabs[top_tabs.length - 4].action = () -> {
            Stage snail = new Stage();
            Image i = new Image(Objects.requireNonNull(Frontend_GUI.class.getResource("snail" + (int)(1 + 8*Math.random()) +".png")).toExternalForm());
            snail.setWidth(i.getWidth());
            snail.setHeight(i.getHeight());
            snail.setResizable(false);
            ImageView iv = new ImageView(i);
            BorderPane r2 = new BorderPane(iv);
            Scene sc = new Scene(r2);
            snail.setScene(sc);
            snail.show();
        };

        top_tabs[top_tabs.length - 3].action = () -> {
            System.out.println("Load");
            Stage s = new Stage();
            //Create a file chooser
            final FileChooser fc = new FileChooser();
            fc.setInitialDirectory(new File(System.getProperty("user.dir")));
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("json"));
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("jsonc"));
            String returnVal = fc.showOpenDialog(s).getAbsolutePath();
            readFromJSON(returnVal);
            filename = returnVal;
        };

        top_tabs[top_tabs.length - 2].action = () -> {
            System.out.println("Save");
            Stage s = new Stage();
            //Create a file chooser
            final FileChooser fc = new FileChooser();
            fc.setInitialDirectory(new File(System.getProperty("user.dir")));
            fc.setInitialFileName(filename == null ? "template.json" : filename);
            writeToJSON(fc.showOpenDialog(s).getAbsoluteFile());
        };

        top_tabs[top_tabs.length - 1].action = () -> {
            System.out.println("Run");
        };

        for (int i = 0; i < subwindows.length; i++)
            createSubwindow(top_managers[i], subwindows[i], top_tabs[i]);

        cmm.setVisible(true);
        for (CanvasModuleManager CaMoMa : top_managers) CaMoMa.setVisible(false);
    }

    private static final int char_offset = 50;

    public void createSubwindow(CanvasModuleManager relative_cmm, String[] windows, CanvasButton controlling_button) {
        final String top_level_window_name = controlling_button.wording;
        //first we create the windows
        final HashMap<String, Integer> window_map = new HashMap<>();
        final CanvasModuleManager[] window_managers = new CanvasModuleManager[windows.length];
        final CanvasButton[] window_buttons = new CanvasButton[windows.length];
        double sum_all_prev_widths = 0;
        for (int i = 0; i < windows.length; i++) {
            window_map.put(windows[i].toLowerCase(), i);
            window_managers[i] = new CanvasModuleManager(gc, margin, top_row_h + second_row_h + margin, pressed_keys);
            window_buttons[i] = new CanvasButton(100, second_row_h, windows[i], null, mediumFont);
            final int finalI = i;
            window_buttons[i].action = () -> {
//                System.out.println("window_buttons[" + finalI + "].action()");
                for (int j = 0; j < window_managers.length; j++) window_managers[j].setVisible(j == finalI);
                base_draw();
            };
            relative_cmm.addModule(window_managers[i], -1, -1);
            relative_cmm.addModule(window_buttons[i],margin + sum_all_prev_widths,2 * margin);
            sum_all_prev_widths += window_buttons[i].w + margin;
        }

        ArrayList<String> config_lines = readFile(configuration_path + slash + top_level_window_name.toLowerCase() + ".txt");
        double[] running_y_offsets = new double[windows.length];
        Arrays.fill(running_y_offsets, 4 * margin);
        for (String line : config_lines) {
            String[] split = line.split(",");
            int index = window_map.getOrDefault(split[0].toLowerCase(), -1);
            if (index == -1) throw new RuntimeException(line + " in " + top_level_window_name.toLowerCase() + ".txt does not exist in windows.txt!");
            switch (split[2].toLowerCase()) {
                case ("field") -> {
                    CanvasLabledTextField temp = new CanvasLabledTextField(400, 30, split[3], split[4], split[5], char_offset, Boolean.parseBoolean(split[6]));
                    window_managers[index].addModule(temp, margin, running_y_offsets[index]);
                    json_entries.put(split[1], temp);
                    running_y_offsets[index] += temp.h + 2 * margin;
                }
                case ("multiselect") -> {
                    CanvasMultiselect temp = new CanvasMultiselect(200, 30);
                    window_managers[index].addModule(temp, margin + 200, running_y_offsets[index]);
                    json_entries.put(split[1], temp);

                    String[] options = new String[split.length - 4];
                    System.arraycopy(split, 4, options, 0, options.length);
                    CanvasMultiselectOptions t2 = new CanvasMultiselectOptions(200, 30, options, temp);
                    window_managers[index].addModule(t2, margin + 200, running_y_offsets[index], true);

                    temp.canvasOptions = t2;

                    CanvasText text = new CanvasText(200, 30, split[3]);
                    window_managers[index].addModule(text, margin, running_y_offsets[index]);
                    running_y_offsets[index] += text.h + 2 * margin;
                }
                case ("checkbox") -> {

                    CanvasCheckbox temp = new CanvasCheckbox(24, Boolean.parseBoolean(split[4]));
                    window_managers[index].addModule(temp, 400 - temp.w, running_y_offsets[index] + 3);
                    json_entries.put(split[1], temp);

                    CanvasText text = new CanvasText(200, 30, split[3]);
                    window_managers[index].addModule(text, margin, running_y_offsets[index]);
                    running_y_offsets[index] += text.h + 2 * margin;
                }
                case ("divider") -> {
                    CanvasDivider div = new CanvasDivider(w, 10, 3, 15, Color.BLACK);
                    window_managers[index].addModule(div, 0, running_y_offsets[index]);
                    running_y_offsets[index] += div.h + 2 * margin;
                }
                case ("title") -> {
                    CanvasTitle t = new CanvasTitle(w, 35, split[3], mediumFont);
                    window_managers[index].addModule(t, 0, running_y_offsets[index]);
                    running_y_offsets[index] += t.h + 2 * margin;
                }
                default -> throw new RuntimeException("invalid item type, " + split[2]);
            }
        }
        final Runnable prev_action = controlling_button.action;
        controlling_button.action = () -> {
//            System.out.println("Controlling Button.action()");
            prev_action.run();
//            System.out.println("\ts1");
//            for (int i = 1; i < window_managers.length; i++) window_managers[i].setVisible(false);
            if (window_buttons.length != 0) {
//                System.out.println("\tlength != 0!");
                window_buttons[0].trigger(); //show 0th subwindow on pressing controller window, disable all others
            }
//            System.out.println("\ts2");
            base_draw();
        };
    }

    public static String configuration_path;

    public static void main(String[] args) {
        if (args.length == 0) throw new RuntimeException("configuration filepath not provided");
        configuration_path = args[0];
        launch();
    }

    public static void readFromJSON (String filepath) {
        ArrayList<String> json_contents = readFile(filepath);
        StringBuilder concat = new StringBuilder();
        for (String l : json_contents) concat.append(l.replaceAll("//.*", "")).append("\n");
        final String json = concat.toString();

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(json);
        Stack<JsonNode> properties_stack = new Stack<>();
        Stack<String> prefix_stack = new Stack<>();
        properties_stack.add(root);
        prefix_stack.add("");

        while (!properties_stack.isEmpty()) {
            final JsonNode node = properties_stack.pop();
            final String local_prefix = prefix_stack.pop();

            if (node.getNodeType() == tools.jackson.databind.node.JsonNodeType.NUMBER
                    || node.getNodeType() == tools.jackson.databind.node.JsonNodeType.STRING) {
//                final String name = local_prefix.substring(local_prefix.lastIndexOf('/') + 1);
//                System.out.println("\t".repeat((int)local_prefix.chars().filter(ch -> ch == '/').count()) + name + " : " + node);
//                System.out.println(local_prefix.substring(1));
                CanvasModule corresp = json_entries.getOrDefault(local_prefix.substring(1), null);
                String node_val = "" + node;
                if (node.getNodeType() == tools.jackson.databind.node.JsonNodeType.STRING) node_val = node_val.substring(1, node_val.length() - 1);
                if (corresp != null ) corresp.setValue(node_val);
                else System.out.println("JSON key not found in configurations (ignored): \"" + local_prefix.substring(1) + "\"");
            } else if (node.getNodeType() == tools.jackson.databind.node.JsonNodeType.OBJECT) {
                final Set<Map.Entry<String, JsonNode>> local_properties = node.properties();
                for (Map.Entry<String, JsonNode> mesj : local_properties) {
                    properties_stack.add(mesj.getValue());
                    prefix_stack.add(local_prefix + "/" + mesj.getKey());
                }
//                System.out.println("\t".repeat((int)local_prefix.chars().filter(ch -> ch == '/').count()) + local_prefix + " -> " + local_properties);
            } else throw new RuntimeException("Unknown JsonNode type " + node.getNodeType());
        }

    }

    public static void writeToJSON (File file) {
        JsonNodeFactory jnf = new JsonNodeFactory();
        ObjectNode root = jnf.objectNode();

        HashMap<String, ObjectNode> nodes = new HashMap<>();
        nodes.put("", root); //root

        for (String key : json_entries.keySet()) {
            final String[] split = ("/" + key).split("/");
            ObjectNode pre_existing = root;
            for (int i = 1; i < split.length - 1; i++) {
                final String local_name = split[i];
                split[i] = split[i - 1] + "/" + split[i];
                ObjectNode does_it_exist = nodes.getOrDefault(split[i], null);
                if (does_it_exist == null) {
                    does_it_exist = jnf.objectNode();
                    nodes.put(split[i], does_it_exist);
                    pre_existing.set(local_name, does_it_exist);
                }
                pre_existing = does_it_exist;
            }

            final String name = split[split.length - 1], str_val = json_entries.get(key).getValue();
            final ObjectNode leaf = nodes.get(split[split.length - 2]);
            try {
                double val = Double.parseDouble(str_val);
                leaf.set(name, jnf.numberNode(val));
            } catch (NumberFormatException e) {
                leaf.set(name, jnf.stringNode(str_val));
            }
        }

        try {
            final FileWriter w = new FileWriter(file);
            ObjectMapper m = new ObjectMapper();
            m.writer().writeValue(w, root);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


}
