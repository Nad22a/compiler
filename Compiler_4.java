
package com.mycompany.compiler_4;

import java.io.*;
import java.util.*;

public class Compiler_4 {
    public static void main(String[] args) {
        String inputFile = "input.txt";
        String outputFile = "tokens.txt";

        try {
            List<String> lines = readFromFile(inputFile);
            List<Lexeme> element_4s = LexicalProcessor.element_4ize(lines);
            SyntaxReview.checkSyntax(lines);
            writeToFile(element_4s, outputFile);

            List<ASTNode> ast = ASTBuilder.buildAST(element_4s);
            

        } catch (IOException e) {
            System.out.println("File error: " + e.getMessage());
        }
    }

    private static List<String> readFromFile(String filePath) throws IOException {
        List<String> lines = new ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader(filePath));
        String l;
        while ((l = br.readLine()) != null) lines.add(l);
        br.close();
        return lines;
    }

    private static void writeToFile(List<Lexeme> element_4s, String outputPath) throws IOException {
        BufferedWriter writer = new BufferedWriter(new FileWriter(outputPath));
        for (Lexeme t : element_4s) {
            writer.write(t.toString());
            writer.newLine();
        }
        writer.close();
    }
}

class Lexeme {
    String category;
    String element_4;

    public Lexeme(String category, String element_4) {
        this.category = category;
        this.element_4 = element_4;
    }

    public String toString() {
        return category + ": " + element_4;
    }
}

class LexicalProcessor {
    private static final Map<String, String> TOKEN_TYPES = new HashMap<>();

    static {
        String[] keywords = {"int", "if", "else", "for", "while", "return", "boolean", "class", "public", "static", "void"};
        String[] symbols = {"(", ")", "{", "}", ";", ","};
        String[] operators = {"+", "-", "*", "/", "=", "==", "!=", "<", ">", "<=", ">="};

        for (String k : keywords) TOKEN_TYPES.put(k, "KEYWORD");
        for (String s : symbols) TOKEN_TYPES.put(s, "SYMBOL");
        for (String o : operators) TOKEN_TYPES.put(o, "OPERATOR");
    }

    public static List<Lexeme> element_4ize(List<String> code) {
        List<Lexeme> element_4s = new ArrayList<>();

        for (String line : code) {
            if (line.trim().startsWith("//")) continue;

            StringBuilder word = new StringBuilder();
            char[] chars = line.toCharArray();
            int i = 0;
            while (i < chars.length) {
                char c = chars[i];

                if (Character.isWhitespace(c)) {
                    if (word.length() > 0) {
                        element_4s.add(classify(word.toString()));
                        word.setLength(0);
                    }
                    i++;
                } else if (TOKEN_TYPES.containsKey(Character.toString(c))) {
                    if (word.length() > 0) {
                        element_4s.add(classify(word.toString()));
                        word.setLength(0);
                    }
                    element_4s.add(new Lexeme(TOKEN_TYPES.get(Character.toString(c)), Character.toString(c)));
                    i++;
                } else if (c == '=' || c == '!' || c == '<' || c == '>') {
                    if (word.length() > 0) {
                        element_4s.add(classify(word.toString()));
                        word.setLength(0);
                    }
                    if (i + 1 < chars.length && chars[i + 1] == '=') {
                        element_4s.add(new Lexeme("OPERATOR", "" + c + chars[i + 1]));
                        i += 2;
                    } else {
                        element_4s.add(new Lexeme("OPERATOR", Character.toString(c)));
                        i++;
                    }
                } else {
                    word.append(c);
                    i++;
                }
            }

            if (word.length() > 0) {
                element_4s.add(classify(word.toString()));
            }
        }

        return element_4s;
    }

    private static Lexeme classify(String element_4) {
        if (TOKEN_TYPES.containsKey(element_4)) {
            return new Lexeme(TOKEN_TYPES.get(element_4), element_4);
        } else if (isNumeric(element_4)) {
            return new Lexeme("NUMBER", element_4);
        } else if (isIdentifier(element_4)) {
            return new Lexeme("IDENTIFIER", element_4);
        } else {
            return new Lexeme("UNKNOWN", element_4);
        }
    }

    private static boolean isNumeric(String s) {
        for (char ch : s.toCharArray()) {
            if (!Character.isDigit(ch)) return false;
        }
        return true;
    }

    private static boolean isIdentifier(String s) {
        if (s.length() == 0 || (!Character.isLetter(s.charAt(0)) && s.charAt(0) != '_')) return false;
        for (char c : s.toCharArray()) {
            if (!Character.isLetterOrDigit(c) && c != '_') return false;
        }
        return true;
    }
}

class SyntaxReview {
    private static final Set<String> declared = new HashSet<>();
    private static final List<String> reserved = Arrays.asList("int", "if", "else", "for", "while", "return");

    public static void checkSyntax(List<String> lines) {
        int brackets = 0;

        for (int i = 0; i < lines.size(); i++) {
            String ln = lines.get(i).trim();
            int lineNum = i + 1;

            if (!ln.isEmpty() && !ln.endsWith(";") && !ln.endsWith("{") && !ln.endsWith("}")
                    && !ln.startsWith("if") && !ln.startsWith("while") && !ln.startsWith("for")) {
                System.out.println("Error at line " + lineNum + ": Missing semicolon.");
            }

            for (char c : ln.toCharArray()) {
                if (c == '{') brackets++;
                else if (c == '}') {
                    brackets--;
                    if (brackets < 0) {
                        System.out.println("Error at line " + lineNum + ": Unmatched closing brace.");
                        brackets = 0;
                    }
                }
            }

            if ((ln.startsWith("if") || ln.startsWith("while") || ln.startsWith("for")) && ln.contains("(")) {
                int p = 0;
                for (char ch : ln.toCharArray()) {
                    if (ch == '(') p++;
                    if (ch == ')') p--;
                }
                if (p != 0) {
                    System.out.println("Error at line " + lineNum + ": Parentheses mismatch.");
                }

                if (ln.endsWith(")") && i + 1 < lines.size() && !lines.get(i + 1).trim().startsWith("{")) {
                    System.out.println("Warning at line " + (i + 2) + ": Control statement should be followed by '{'.");
                }
            }

            if (ln.startsWith("int ")) {
                String[] parts = ln.split(" ");
                if (parts.length > 1) {
                    String name = parts[1].replace(";", "");
                    if (declared.contains(name)) {
                        System.out.println("Error at line " + lineNum + ": Variable '" + name + "' is already declared.");
                    } else {
                        declared.add(name);
                    }
                }
            }

            String[] words = ln.split("[^a-zA-Z0-9_]");
            for (String w : words) {
                if (w.length() > 0 && Character.isLetter(w.charAt(0)) && !reserved.contains(w) && !declared.contains(w)) {
                    System.out.println("Error at line " + lineNum + ": Variable '" + w + "' used before declaration.");
                }
            }
        }

        if (brackets > 0) {
            System.out.println("Error: Missing closing brace.");
        }
    }
}

class ASTNode {
    String type, value;
    public ASTNode(String type, String value) {
        this.type = type;
        this.value = value;
    }
}

class ASTBuilder {
    public static List<ASTNode> buildAST(List<Lexeme> lexemes) {
        List<ASTNode> tree = new ArrayList<>();
        for (Lexeme l : lexemes) {
            tree.add(new ASTNode(l.category, l.element_4));
        }
        return tree;
    }
}


