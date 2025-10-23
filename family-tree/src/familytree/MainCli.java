package familytree;

import familytree.factory.PersonFactory;
import familytree.model.*;
import familytree.render.IndentedRenderer;
import familytree.render.LineRenderer;
import familytree.render.Renderer;
import familytree.service.FamilyTree;
import familytree.traversal.BFSTraversal;
import familytree.traversal.DFSTraversal;
import familytree.traversal.TraversalStrategy;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.Scanner;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.function.Function;

/**
 * Simple CLI. Commands:
 * ADD_PERSON "<Full Name>" <Gender> <BirthYear> [DeathYear]
 * ADD_PARENT_CHILD <parentId> <childId>
 * MARRY <personAId> <personBId> <Year>
 * DIVORCE <personId> <Year>
 * ANCESTORS <personId> <generations>
 * DESCENDANTS <personId> <generations>
 * SIBLINGS <personId>
 * SHOW <personId>
 * SET_TRAVERSAL DFS|BFS
 * EXIT
 */
public class MainCli {
    public static void main(String[] args) {
        TraversalStrategy defaultStrategy = new BFSTraversal();
        FamilyTree tree = new FamilyTree(defaultStrategy);
        Renderer renderer = new IndentedRenderer();

        Scanner sc = new Scanner(System.in);
        System.out.println("FamilyTree CLI. Type EXIT to quit.");
        while (true) {
            System.out.print("> ");
            if (!sc.hasNextLine()) break;
            String line = sc.nextLine().trim();
            if (line.isBlank()) continue;
            String[] parts = splitCommand(line);
            String cmd = parts[0].toUpperCase();
            try {
                switch (cmd) {
                    case "ADD_PERSON" -> {
                        if (parts.length < 4) {
                            System.out.println("Usage: ADD_PERSON \"Full Name\" GENDER BIRTH [DEATH]");
                            break;
                        }
                        String name = parts[1];
                        Gender g = Gender.fromString(parts[2]);
                        int birth = Integer.parseInt(parts[3]);
                        Integer death = parts.length >= 5 ? Integer.valueOf(parts[4]) : null;
                        Person p = PersonFactory.create(name, g, birth, death);
                        tree.addPerson(p);
                        System.out.println("-> " + p.getId());
                    }
                    case "ADD_PARENT_CHILD" -> {
                        if (parts.length != 3) { System.out.println("Usage: ADD_PARENT_CHILD parentId childId"); break; }
                        tree.addParentChild(parts[1], parts[2]);
                        System.out.println("OK");
                    }
                    case "MARRY" -> {
                        if (parts.length != 4) { System.out.println("Usage: MARRY idA idB year"); break; }
                        tree.marry(parts[1], parts[2], Integer.parseInt(parts[3]));
                        System.out.println("OK");
                    }
                    case "DIVORCE" -> {
                        if (parts.length != 3) { System.out.println("Usage: DIVORCE id year"); break; }
                        tree.divorce(parts[1], Integer.parseInt(parts[2]));
                        System.out.println("OK");
                    }
                    case "ANCESTORS" -> {
                        if (parts.length != 3) { System.out.println("Usage: ANCESTORS id generations"); break; }
                        int gen = Integer.parseInt(parts[2]);
                        String out = renderer.renderAncestors(parts[1], tree.getPersons(), id ->
                                tree.getPerson(id).map(Person::getParentIds).orElse(Collections.emptySet()), gen
                        );
                        System.out.println(out);
                    }
                    case "DESCENDANTS" -> {
                        if (parts.length != 3) { System.out.println("Usage: DESCENDANTS id generations"); break; }
                        int gen = Integer.parseInt(parts[2]);
                        String out = renderer.renderDescendants(parts[1], tree.getPersons(), id ->
                                tree.getPerson(id).map(Person::getChildIds).orElse(Collections.emptySet()), gen
                        );
                        System.out.println(out);
                    }
                    case "SIBLINGS" -> {
                        if (parts.length != 2) { System.out.println("Usage: SIBLINGS id"); break; }
                        List<Person> sibs = tree.siblingsOf(parts[1]);
                        if (sibs.isEmpty()) System.out.println("<none>");
                        else sibs.forEach(s -> System.out.println(s.summaryLine()));
                    }
                    case "SHOW" -> {
                        if (parts.length != 2) { System.out.println("Usage: SHOW id"); break; }
                        Person p = tree.getPerson(parts[1]).orElseThrow(() -> new IllegalArgumentException("Unknown id"));
                        System.out.println(renderer.renderOneLine(p));
                    }
                    case "SET_TRAVERSAL" -> {
                        if (parts.length != 2) { System.out.println("Usage: SET_TRAVERSAL DFS|BFS"); break; }
                        String t = parts[1].toUpperCase();
                        if (t.equals("DFS")) tree.setTraversalStrategy(new DFSTraversal());
                        else tree.setTraversalStrategy(new BFSTraversal());
                        System.out.println("OK");
                    }
                    case "SET_RENDERER" -> {
                        if (parts.length != 2) { System.out.println("Usage: SET_RENDERER LINE|INDENT"); break; }
                        String r = parts[1].toUpperCase();
                        if (r.equals("LINE")) renderer = new LineRenderer();
                        else renderer = new IndentedRenderer();
                        System.out.println("OK");
                    }
                    case "EXIT" -> { System.out.println("bye"); return; }
                    default -> System.out.println("Unknown command: " + cmd);
                }
            } catch (Exception ex) {
                System.out.println("ERROR: " + ex.getMessage());
            }
        }
    }

    private static String[] splitCommand(String line) {
        List<String> tokens = new ArrayList<>();
        int i = 0;
        while (i < line.length()) {
            if (Character.isWhitespace(line.charAt(i))) { i++; continue; }
            if (line.charAt(i) == '"') {
                int j = line.indexOf('"', i+1);
                if (j < 0) j = line.length();
                tokens.add(line.substring(i+1, j));
                i = j+1;
            } else {
                int j = i;
                while (j < line.length() && !Character.isWhitespace(line.charAt(j))) j++;
                tokens.add(line.substring(i, j));
                i = j;
            }
        }
        return tokens.toArray(new String[0]);
    }
}
