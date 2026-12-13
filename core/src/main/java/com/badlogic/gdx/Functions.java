package com.badlogic.gdx;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Set;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Functions extends ApplicationAdapter {
    private SpriteBatch batch;
    private Texture image;
    private BitmapFont font;
    private Stage stage;
    private Skin skin;
    private TextField equationField;
    private TextureRegion hornetR;
    private float[][] graph;
    private int thickness;
    private int counter;
    private OrthographicCamera cam;
    private float rotationSpeed;
    float graph_height;
    float graph_width;
    int num_points;
    int graph_scale;
    boolean graphing;

    @Override
    public void create() {
        graphing = false;
        rotationSpeed = 0.5f;
        batch = new SpriteBatch();
        image = new Texture("libgdx.png");
        Texture hornet = new Texture("Horny.png");
        hornetR = new TextureRegion(hornet,200,0,1500,600);

        font = new BitmapFont();
        font.setColor(Color.WHITE);
        font.getData().setScale(2.0f);

        stage = new Stage(new ScreenViewport());
        skin = new Skin(Gdx.files.internal("flat-earth/skin/flat-earth-ui.json"));
        equationField = new TextField("", skin);
        Table inputRow = new Table();
        inputRow.setFillParent(true);
        inputRow.top().left().pad(24);
        inputRow.add(new Label("Input function", skin)).left().padRight(12);
        inputRow.add(equationField).width(500).height(48);
        stage.addActor(inputRow);
        Gdx.input.setInputProcessor(stage);

        graph_scale = 16;
        num_points = 1024;
        graph = new float[num_points][4];
        counter = 0;
        thickness = 10;

        equationField.setTextFieldListener((field, key) -> {
            if (key == '\n') {
                String equation = field.getText().trim();
                if (!equation.isEmpty()) {
                    Node tree = createTree(equation, "x");
                    float point = (float)evaluateTree(tree, "x",0);
                    float lastX = 0;
                    float increment = 20.0f/num_points;
                    int index = 0;
                    for (float i = -10; i < 10; i += increment) {
                        float curr = (float) evaluateTree(tree, "x", i);
                        float height = (float) Math.sqrt(Math.pow(curr - point, 2) + Math.pow((i - lastX), 2));
                        float angle = (float) -(57.2958*Math.atan((i-lastX)/(curr-point)));
                        System.out.println("Point: " + point + ", lastX: " + lastX+ ", angle: "+angle);
                        //draw (Texture texture, float x, float y, float originX, float originY, float width, float height, float scaleX, float scaleY, float rotation, int srcX, int srcY, int srcWidth, int srcHeight, boolean flipX, boolean flipY)
                        graph[index] = new float[] {lastX, point, height, angle};
                        point = curr;
                        lastX = i;
                        index++;
                    }
                    graph_height = point-graph[0][1];
                    graph_width = lastX-graph[0][0];
                    graphing = true;
                }
            }
        });
        /* 
        Scanner input = new Scanner(System.in);
        System.out.print("What equation would you like to solve for: ");
        String equation = "";
        if (!input.hasNextLine()) {
            System.out.println("No input provided.");

        }
        else {
            equation = input.nextLine();
        }
        
        Node tree = createTree(equation, "x");
        System.out.print("What operation would you like to do on the function (press ENTER to graph function): ");
        String function = input.nextLine();
        while (!function.isEmpty()) {
            if (function.equals("help")) {
                System.out.println("Operations: Take the numerical derivative at a point -\n derivative(String variable, double value)\n"+
                    "take the numerical integral at a range -\n integral(double domainMin, double domainMax)\n"+
                    "take the numerical integral at a range using Left-hand riemands sums, less accurate -\n integralLRS(double domainMin, double domainMax)\n"+
                    "Find the leftmost zero of a function -\n nsolve(double lowerBound, double upperBound)\n"+
                    "Get the symbolic derivative of entered function symbolicDerivative(String varaible)");
            }
            else if (function.startsWith("nsolve")) {
                String[] outputList = function.split(",");
                double lowBound = Double.parseDouble(outputList[0].substring(7));
                double upperBound = Double.parseDouble(outputList[1].substring(0,outputList[1].length()-1));
                System.out.println(equation+", "+lowBound+", "+upperBound);
                System.out.println("Result: "+nsolve(tree,lowBound,upperBound));

            }
            else if (function.startsWith("integral")) {
                String[] outputList = function.split(",");
                double lowBound = Double.parseDouble(outputList[0].substring(9));
                double upperBound = Double.parseDouble(outputList[1].substring(0,outputList[1].length()-1));
                System.out.println("Integral: "+integral(equation, lowBound, upperBound));
            }
            else if (function.startsWith("integralLRS")) {
                String[] outputList = function.split(",");
                double lowBound = Double.parseDouble(outputList[0].substring(12));
                double upperBound = Double.parseDouble(outputList[1].substring(0,outputList[1].length()-1));
                System.out.println("IntegralLRS: "+integralLRS(equation, lowBound, upperBound));
            }
            else if (function.startsWith("derivative")) {
                String[] outputList = function.split(",");
                String variable = outputList[0].substring(11);
                double value = Double.parseDouble(outputList[1].substring(0,outputList[1].length()-1));
                //System.out.println(equation+", "+variable+", "+value);
                System.out.println("derivative: "+derivative(equation, variable,value));
            }
            else if (function.startsWith("symbolicDerivative")) {
                String variable = function.substring(19,function.length()-1);
                Node deriv = symbolicDerivative(tree, variable);
                printTree(deriv);
                tree = deriv;
            }
            System.out.print(": ");
            function = input.nextLine();
        }
        input.close();
        */
        System.out.println("Width: "+graph_width+", Height: "+ graph_height);
        cam = new OrthographicCamera(graph_width, graph_height);
        // cam = new OrthographicCamera(1600, 800);
        cam.position.set(graph_width / 2f, graph_height / 2f, 0);
        // cam.position.set(300, 100, 0);
        cam.update();
    }

    @Override
    public void render() {
        //handleInput();
        cam.update();
        batch.setProjectionMatrix(cam.combined);
        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);
        batch.begin();
        if (graphing) {
            
            for (float[] floats : graph) {
                batch.draw(hornetR, floats[0]*graph_scale+Gdx.graphics.getWidth()/2, floats[1]*graph_scale+Gdx.graphics.getHeight()/2, floats[2]*graph_scale/2, 0, thickness, floats[2], 1, graph_scale, floats[3]);
            } 
        }

        batch.end();

        stage.act(Gdx.graphics.getDeltaTime());
        stage.draw();

        counter++;
    }

    @Override
    public void dispose() {
        batch.dispose();
        image.dispose();
        stage.dispose();
        skin.dispose();
    }
    @Override
    public void resize(int width, int height) {
        // cam.viewportWidth = graph_width;
        // cam.viewportHeight = graph_height;
        // cam.update();
        cam.setToOrtho(false, width, height);
        stage.getViewport().update( width, height, true);
    }
    private void handleInput() {
        if (Gdx.input.isKeyPressed(Input.Keys.A)) {
            cam.zoom += 0.01f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.Q)) {
            cam.zoom -= 0.01f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            cam.translate(-1, 0, 0);
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            cam.translate(1, 0, 0);
        }
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            cam.translate(0, -1, 0);
        }
        if (Gdx.input.isKeyPressed(Input.Keys.UP)) {
            cam.translate(0, 1, 0);
        }
        /*
        if (Gdx.input.isKeyPressed(Input.Keys.W)) {
            cam.rotate(-rotationSpeed, 0, 0, 1);
        }
        if (Gdx.input.isKeyPressed(Input.Keys.E)) {
            cam.rotate(rotationSpeed, 0, 0, 1);
        }
        */
        cam.zoom = MathUtils.clamp(cam.zoom, 0.1f, 100/cam.viewportWidth);

        float effectiveViewportWidth = cam.viewportWidth * cam.zoom;
        float effectiveViewportHeight = cam.viewportHeight * cam.zoom;

        cam.position.x = MathUtils.clamp(cam.position.x, effectiveViewportWidth / 2f, 100 - effectiveViewportWidth / 2f);
        cam.position.y = MathUtils.clamp(cam.position.y, effectiveViewportHeight / 2f, 100 - effectiveViewportHeight / 2f);
    }
    public static void main(String[] args)
    {

        /*
        // (((sin(x)^3)*15)-15)/(((sin(x)^2*15)^-1)-15)*15
        // (x^2)*sin(x)-(3*x)+2
        System.out.println(eval("x^2-25","x",0));
        System.out.println(advEval("(((sin(x)^3)*15)-15)/(((sin(x)^2*15)^-1)-15)*15","x",2));
        long startTime = System.nanoTime();
        System.out.println("Result: "+nsolve(equation,lowBound,upperBound));
        long endTime = System.nanoTime();
        System.out.println("Time taken in ms: "+(endTime-startTime)/1000000);
        long startTime = System.nanoTime();
        System.out.println("Integral of "+equation+" with Traps: "+integralTrap(equation, lowBound, upperBound));
        long endTime = System.nanoTime();
        System.out.println("Time taken in ms: "+(endTime-startTime)/1000000);
        startTime = System.nanoTime();
        System.out.println("Integral of "+equation+" with LRS: "+integral(equation, lowBound, upperBound));
        endTime = System.nanoTime();
        System.out.println("Time taken in ms: "+(endTime-startTime)/1000000);
        Node base = createTree("x^2+x*2+5","x");
        System.out.println(base);
        System.out.println(evaluateTree(base,"x",3));
        startTime = System.nanoTime();
        System.out.println(symbolicDerivative(base, "x"));
        endTime = System.nanoTime();
        System.out.println(endTime-startTime);
        */
    }
    public static Node createBinaryNode(String value, String left, String right) {
        return createBinaryNode(value, new Node(left), new Node(right));
    }
    public static Node createBinaryNode(String value, Node left, Node right) {
        if (value.equals("*")){
            if (left.getValue().equals("0") || right.getValue().equals("0")) {
                System.out.println(value+", "+left+", "+right);
                return new Node("0");
            }
            if (left.getValue().equals("1")){
                if (right.type() == 2) {
                    BinaryNode bin = (BinaryNode)right;
                    return createBinaryNode(bin.getValue(),bin.getLeft(),bin.getRight());
                }
                return right;
            }
            if (right.getValue().equals("1")) {
                if (left.type() == 2) {
                    BinaryNode bin = (BinaryNode)left;
                    return createBinaryNode(bin.getValue(),bin.getLeft(),bin.getRight());
                }
                return left;
            }
            if (left.type() == 2 && left.getValue().equals("/")) {
                //System.out.print("Left is division");
                Node divisor = ((BinaryNode)left).getRight();
                if (right.getValue().equals("^") && divisor.getValue().equals(((BinaryNode)right).getLeft().getValue())) {
                    return createBinaryNode("^",new Node(divisor.getValue()),new Node((Double.parseDouble(((BinaryNode)right).getRight().getValue())-1)));
                }
                if (right.type() == 0 && ((BinaryNode)left).getRight().getValue().equals(right.getValue())) {
                    return new Node("1");
                }
            }

        }
        if (value.equals("+")) {
            if (left.getValue().equals("0")){
                if (right.type() == 2) {
                    BinaryNode bin = (BinaryNode)right;
                    return createBinaryNode(bin.getValue(),bin.getLeft(),bin.getRight());
                }
                return right;
            }
            if(right.getValue().equals("0")) {
                if (left.type() == 2) {
                    BinaryNode bin = (BinaryNode)left;
                    return createBinaryNode(bin.getValue(),bin.getLeft(),bin.getRight());
                }
                return left;
            }

        }
        if (value.equals("^") && right.getValue().equals("1")) {
            if (left.type() == 2) {
                BinaryNode bin = (BinaryNode)left;
                return createBinaryNode(bin.getValue(),bin.getLeft(),bin.getRight());
            }
            return left;
        }
        return new BinaryNode(value, left, right);
    }
    public static void printTree(Node tree) {
        printTree("", tree, false);
    }
    public static void printTree(String buffer, Node base, boolean isLeft) {
        System.out.println(buffer+ (isLeft ? "|--" : "|__")+base.getValue());
        if (base.type() == 2) {
            BinaryNode tree = (BinaryNode) base;
            printTree(buffer+"| ",tree.getLeft(),true);
            printTree(buffer+"  ",tree.getRight(),false);
        }
        else if (base.type() == 1) {
            UnaryNode tree = (UnaryNode) base;
            printTree(buffer+"  ",tree.getChild(),false);
        }
    }
    public static Node createTree(String equation, String variable) {
        ArrayDeque<Node> values = new ArrayDeque<>();
        ArrayDeque<Node> operations = new ArrayDeque<>();
        int layerCount = 0;
        Set<String> base10 = Set.of("0","1","2","3","4","5","6","7","8","9");
        Set<String> operators = Set.of("+","-","*","/","^", ")");
        for (int i = 0; i < equation.length(); i++) {
            String letter = equation.substring(i,i+1);
            if (letter.equals(" ")) continue;
            else if (letter.equals(variable)) {
                values.addFirst(new Node(letter));
            }
            else if(letter.equals("(")) layerCount++;
            else if (letter.equals(")")) layerCount--;
            else if (base10.contains(letter)) {
                int index = equation.length();
                for (int j = i+1; j < equation.length(); j++) {
                    String character = equation.substring(j,j+1);
                    if (character.equals("E")) {
                        j++;
                    }
                    if (operators.contains(character)) {
                        index = j;
                        break;
                    }
                }
                values.addFirst(new Node(equation.substring(i,index)));
                i = index-1;
            }
            else if (operators.contains(letter)) {
                while (!operations.isEmpty()) {
                    if (operations.peek().getLayer() > layerCount) {
                        evaluateOperation(values,operations);
                    }
                    else if (operations.peek().getLayer() == layerCount && getOrder(operations.peek().getValue()) > getOrder(letter)) {
                        evaluateOperation(values, operations);
                    }
                    else {
                        break;
                    }
                }
                operations.addFirst(new Node(letter, layerCount));
            }

            else if (i < equation.length()-2){
                String function = equation.substring(i,i+3);
                while (!operations.isEmpty() && operations.peek().getLayer() > layerCount) {
                    evaluateOperation(values,operations);
                }
                operations.addFirst(new Node(function, layerCount));
                i += 2;
            }
            else {
                System.out.println("Invalid input: "+equation);
            }
        }
        while (operations.peek() != null) {
            evaluateOperation(values, operations);
        }
        return values.peek();
    }
    public static int getOrder(String operation) {
        switch (operation) {
            case "-":
            case "+":
                return 1;
            case "*":
            case "/":
                return 2;
            case "^":
                return 3;
            default:
                return 4;
        }
    }
    public static void evaluateOperation(ArrayDeque<Node> nodes, ArrayDeque<Node> operations) {
        Node op = operations.poll();
        if (op.getValue().length() > 1) {
            Node child = nodes.poll();
            nodes.addFirst(new UnaryNode(op.getValue(),child));
        }
        else {
            Node right = nodes.poll();
            Node left = nodes.poll();
            nodes.addFirst(createBinaryNode(op.getValue(),left,right));
        }
    }
    public static double evaluateTree(Node base, String variable, double value) {
        if (base.type() == 0) {
            if (base.getValue().equals(variable)) {
                return value;
            }
            return Double.parseDouble(base.getValue());
        }
        else if (base.type() == 1) {
            UnaryNode node = (UnaryNode) base;
            String function = base.getValue();
            switch (function) {
                case "lne":
                    return Math.log(evaluateTree( node.getChild(), variable, value));
                case "sin":
                    return Math.sin(evaluateTree( node.getChild(),variable, value));
                case "cos":
                    return Math.cos(evaluateTree( node.getChild(), variable, value));
                case "tan":
                    return Math.tan(evaluateTree( node.getChild(), variable, value));
                case "csc":
                    return 1/Math.sin(evaluateTree( node.getChild(),variable, value));
                case "sec":
                    return 1 / Math.cos(evaluateTree( node.getChild(), variable, value));
                case "cot":
                    return 1 / Math.tan(evaluateTree( node.getChild(), variable, value));
                case "log":
                    return Math.log10(evaluateTree( node.getChild(), variable, value));
                case "abs":
                    return Math.abs(evaluateTree( node.getChild(), variable, value));
                default:
                    System.out.println("Invalid Function: "+function);
                    return 0;
            }
        }
        else {
            BinaryNode node = (BinaryNode) base;
            switch(node.getValue()) {
                case "+":
                    return evaluateTree(node.getLeft(), variable, value) + evaluateTree(node.getRight(), variable, value);
                case "-":
                    return evaluateTree(node.getLeft(), variable, value) - evaluateTree(node.getRight(), variable, value);
                case "/":
                    return evaluateTree(node.getLeft(), variable, value) / evaluateTree(node.getRight(), variable, value);
                case "*":
                    return evaluateTree(node.getLeft(), variable, value) * evaluateTree(node.getRight(), variable, value);
                case "^":
                    return Math.pow(evaluateTree(node.getLeft(), variable, value), evaluateTree(node.getRight(), variable, value));
            }
        }
        return 0;
    }
    public static Node symbolicDerivative(Node equation, String variable) {
        Set<String> base10 = Set.of("0","1","2","3","4","5","6","7","8","9");
        System.out.println(equation);
        if (equation.type() == 2) {
            BinaryNode tree = (BinaryNode) equation;
            Node left = tree.getLeft();
            Node right = tree.getRight();
            Node reNode;
            switch (tree.getValue()) {
                case "+":
                    return createBinaryNode("+",symbolicDerivative(left,variable),symbolicDerivative(right,variable));
                case "-":
                    return createBinaryNode("-",symbolicDerivative(left,variable),symbolicDerivative(right,variable));
                case "*":
                    if (base10.contains(left.getValue())) {
                        return createBinaryNode("*", new Node(left.getValue()), symbolicDerivative(right,variable));
                    }
                    if (base10.contains(right.getValue())) {
                        return createBinaryNode("*", new Node(right.getValue()), symbolicDerivative(left,variable));
                    }
                    reNode = createBinaryNode("+",createBinaryNode("*",symbolicDerivative(left,variable),right),
                        createBinaryNode("*",symbolicDerivative(right,variable),left));
                    //printTree(reNode);
                    return reNode;
                case "/":
                    if (base10.contains(left.getValue())) {
                        return createBinaryNode("/", new Node(left.getValue()), symbolicDerivative(right,variable));
                    }
                    if (base10.contains(right.getValue())) {
                        return createBinaryNode("/", symbolicDerivative(left,variable),new Node(right.getValue()));
                    }
                    reNode = createBinaryNode("/",createBinaryNode("-",
                            createBinaryNode("*",symbolicDerivative(left,variable),right),createBinaryNode("*",symbolicDerivative(right,variable),left)),
                        createBinaryNode("^",right,new Node("2")));
                    //xprintTree(reNode);
                    return reNode;
                case "^":
                    if (base10.contains(right.toString())) {
                        if (variable.equals(left.toString())) {
                            return createBinaryNode("*",right,
                                createBinaryNode("^",new Node(variable),new Node((Integer.toString(Integer.parseInt(right.toString())-1)))));
                        }
                        else {
                            return createBinaryNode("*",createBinaryNode("*",right,
                                createBinaryNode("^",tree,new Node((Integer.toString(Integer.parseInt(right.toString())-1))))),symbolicDerivative(left,variable));
                        }
                    }
                    System.out.println(left+" "+right);
                    return createBinaryNode("*",tree,
                        symbolicDerivative(createBinaryNode("*",new UnaryNode("lne",left),right),variable));
                default:
                    return new Node("Invalid operation");
            }
        }
        if (equation.type() == 1) {
            UnaryNode tree = ((UnaryNode) equation);
            Node child = tree.getChild();
            switch (tree.getValue()) {
                case "sin":
                    return createBinaryNode("*",symbolicDerivative(child,variable),new UnaryNode("cos",child));
                case "cos":
                    return createBinaryNode("*",new Node("-1"),createBinaryNode("*",symbolicDerivative(child,variable),new UnaryNode("sin",child)));
                case "lne":
                    return createBinaryNode("*",createBinaryNode("/",new Node("1"),child),symbolicDerivative(child,variable));
                case "log":
                    return createBinaryNode("*",new UnaryNode("ln",new Node(10)),createBinaryNode("*",createBinaryNode("/",new Node("1"),child),symbolicDerivative(child,variable)));
                case "abs":
                    return createBinaryNode("*",createBinaryNode("/",child,tree),symbolicDerivative(child,variable));
                case "tan":
                    return createBinaryNode("*",createBinaryNode("^",new UnaryNode("sec",child),new Node("2")),symbolicDerivative(child,variable));
                case "sec":
                    return createBinaryNode("*",createBinaryNode("*",new UnaryNode("sec",tree),new UnaryNode("tan",tree)),symbolicDerivative(child, variable));
                default:
                    return new Node("Invalid Function");
            }
        }
        if (equation.getValue().equals(variable)) {
            return new Node("1");
        }
        System.out.println(equation);
        return new Node("0");
    }
    public static double derivative(String equation, String variable, double value) {
        Node tree = createTree(equation, variable);
        return (evaluateTree(tree, variable, value+.0001)-evaluateTree(tree, variable, value-.0001))/.0002;
    }
    public static double integralLRS(String equation, double domainMin, double domainMax) {
        double increment = .001;
        double sum = 0;
        Node tree = createTree(equation, "x");
        for (double i = domainMin; i < domainMax; i += increment) {
            sum += evaluateTree(tree,"x", i)*increment;
        }
        return sum;
    }
    public static double integral(String equation, double domainMin, double domainMax) {
        double increment = .01;
        double sum = 0;
        Node tree = createTree(equation, "x");
        double prev = evaluateTree(tree,"x",domainMin);
        for (double i = domainMin+increment; i < domainMax; i += increment) {
            double value = evaluateTree(tree, "x", i);
            sum += (value+prev)*increment/2;
            prev = value;

        }
        return sum;
    }
    public static double nsolve(Node tree,double domainMin, double domainMax) {
        double increment = Math.abs(domainMax-domainMin)/11;
        if (increment < .0001) return 0;
        System.out.println("Increment: "+increment);
        if (increment == 0) {
            System.out.println("Value not found");
            return 0;
        }
        ArrayList<XYpoint> indexs = new ArrayList<>();
        double mostZero = Math.abs(evaluateTree(tree, "x", domainMin));
        if (mostZero < 0.000000000001) {
            System.out.println("Zero? "+mostZero);
            return domainMin;
        }
        indexs.add(new XYpoint(domainMin, mostZero));
        // System.out.println("mostZero: "+ mostZero+", zeroIndex: "+zeroIndex);
        for (double i = domainMin+increment; i < domainMax; i += increment) {
            double value = Math.abs(evaluateTree(tree, "x", i));
            // System.out.println("i: "+i+",value: "+value);
            if (Double.isNaN(value)) continue;
            if (value < indexs.get(0).y) {
                if (value < 0.0000000001) {
                    System.out.println("Zero: "+value);
                    if (Math.abs(i) < 0.0000000001) i = 0;
                    return i;
                }
                indexs.add(0, new XYpoint(i,value));
            }
            else {
                int start = 0;
                int end = indexs.size()-1;
                int pivot = start+end >>> 1;
                while (start < end) {
                    if (value < indexs.get(pivot).y) {
                        end = pivot;
                        pivot = start+end >>> 1;
                    }
                    else {
                        start = pivot+1;
                        pivot = start+end >>> 1;
                    }
                }

                indexs.add(pivot, new XYpoint(i,value));
            }
        }
        /* System.out.print("[");
        for (XYpoint point : indexs) {
            System.out.print(point+", ");
        }
        System.out.print("]");
        */
        System.out.println("MostZeroX: "+indexs.get(0));
        int curr = 0;
        Double result = reNSolve(tree, indexs.get(curr).x-increment, indexs.get(curr).x+increment);
        while (result == null) {
            curr++;
            if (curr == indexs.size()) {
                System.out.println("There is no zero in Ba Sing Sai");
                return 0;
            }
            result = reNSolve(tree, indexs.get(curr).x-increment, indexs.get(curr).x+increment);
        } ;
        return result;
    }
    public static Double reNSolve(Node base, double domainMin, double domainMax) {
        double increment = Math.abs(domainMax-domainMin)/50;
        if (increment < .00000000001) {
            System.out.println("Nothing here: " + domainMin);
            return null;
        }
        System.out.println("Increment: "+increment);
        double mostZero = Math.abs(evaluateTree(base, "x", domainMin));
        if (mostZero < 0.000000000001) {
            System.out.println("Zero? "+mostZero);
            return domainMin;
        }
        double zeroIndex = domainMin;
        // System.out.println("mostZero: "+ mostZero+", zeroIndex: "+zeroIndex);
        for (double i = domainMin+increment; i < domainMax; i += increment) {
            double value = Math.abs(evaluateTree(base, "x", i));
            // System.out.println("i: "+i+",value: "+value);
            if (value < mostZero) {
                if (value < 0.0000000001) {
                    System.out.println("Zero: "+value);
                    if (Math.abs(i) < 0.0000000001) i = 0;
                    return i;
                }
                mostZero = value;
                zeroIndex = i;
            }
        }
        System.out.println("MostZeroX: "+zeroIndex);
        return reNSolve(base, zeroIndex-increment, zeroIndex+increment);
    }
}
