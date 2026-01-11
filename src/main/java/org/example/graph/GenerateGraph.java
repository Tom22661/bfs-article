package org.example.graph;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class GenerateGraph {
    private final Graph<Node, String> graph = new Graph<>();
    public enum Diameter {
        SMALL, LARGE
    }

    public GenerateGraph(Diameter diameter) {
        JsonNode jsonNode;
        try {
            jsonNode = readJsonFile();
        } catch (IOException e) {
            System.out.println("Failed to read JSON file\n" + e.getMessage());
            throw new Error("Failed to read JSON file\n" + e.getMessage());
        }
        if (jsonNode != null) {
            generateGraphFromJson(jsonNode, diameter);
            return;
        }
        generateLargeGraph();
    }

    private JsonNode readJsonFile() throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.readTree(new File("src/main/resources/municipalities.json"));
    }

    public Graph<Node, String> getGraph() {
        return graph;
    }

    private void generateGraphFromJson(JsonNode jsonNode, Diameter diameter) {
        var value = jsonNode.get("value");
        if (Objects.equals(value, null)) {
            generateLargeGraph();
        }
        Map<String, List<Node>> nodes = new HashMap<>();

        Node lastNode = null;

        for (JsonNode node : value) {
            var nodeCode = node.get("Code_26").asText();
            var nodeList = nodes.computeIfAbsent(nodeCode, _ -> new ArrayList<>());
            var newNode = new Node(node.get("Naam_2").asText());

            if (nodes.get(nodeCode).isEmpty() && !Objects.equals(lastNode, null)
                    || (diameter == Diameter.SMALL && !Objects.equals(lastNode, null))
            ) {
                newNode.addNeighbor(lastNode);
            }

            if (diameter == Diameter.LARGE) {
                newNode.addNeighbors(nodeList);
            }

            nodeList.add(newNode);
            lastNode = newNode;
            graph.addNode(newNode);
        }
    }

    private void generateLargeGraph() {
        List<String> municipalities = Arrays.asList(
                "Amsterdam", "Rotterdam", "The Hague", "Utrecht", "Eindhoven",
                "Tilburg", "Groningen", "Almere", "Breda", "Nijmegen",
                "Enschede", "Haarlem", "Arnhem", "Zaanstad", "Amersfoort",
                "Apeldoorn", "Haarlemmermeer", "Den Bosch", "Zwolle", "Zoetermeer",
                "Leiden", "Maastricht", "Dordrecht", "Ede", "Alkmaar",
                "Emmen", "Westland", "Venlo", "Delft", "Deventer",
                "Sittard-Geleen", "Oss", "Helmond", "Hilversum", "Amstelveen",
                "Nissewaard", "Hengelo", "Purmerend", "Roosendaal", "Schiedam",
                "Lelystad", "Leeuwarden", "Alphen aan den Rijn", "Almelo", "Hoorn",
                "Vlaardingen", "Gouda", "Assen", "Bergen op Zoom", "Capelle aan den IJssel",
                "Veenendaal", "Katwijk", "Zeist", "Nieuwegein", "Rijswijk",
                "Hardenberg", "Doetinchem", "Kerkrade", "Weert", "Woerden",
                "Súdwest-Fryslân", "Middelburg", "Barneveld", "Oosterhout", "Heerhugowaard",
                "Ridderkerk", "Tiel", "Waalwijk", "Heerlen", "Houten",
                "Gorinchem", "Heerenveen", "Roermond", "Velsen", "Beverwijk",
                "Goes", "Hoogeveen", "Lansingerland", "Pijnacker-Nootdorp", "Rheden",
                "Zutphen", "Noordoostpolder", "Borne", "Culemborg", "Dronten",
                "Geldrop-Mierlo", "Hellevoetsluis", "Horst aan de Maas", "Krimpen aan den IJssel", "Meppel",
                "Oldenzaal", "Renkum", "Rijssen-Holten", "Steenwijkerland", "Uden",
                "Valkenswaard", "Veendam", "Vught", "Wageningen", "Wassenaar"
        );

        Map<String, List<String>> adjacencyList = populateList(new HashMap<>());

        // Create fixed size array to store nodes
        Node[] nodes = new Node[municipalities.size()];

        for (int i = 0; i < municipalities.size(); i++) {
            nodes[i] = new Node(municipalities.get(i));
            graph.addNode(nodes[i]);
        }

        for (Node node : nodes) {
            List<String> neighbors = adjacencyList.get(node.getValue());
            if (neighbors != null) {
                for (String neighborName : neighbors) {
                    Node neighbor = findNodeByName(nodes, neighborName);
                    if (neighbor != null) {
                        node.addNeighbor(neighbor);
                    }
                }
            }
        }
    }

    private Node findNodeByName(Node[] nodes, String name) {
        for (Node node : nodes) {
            if (node.getValue().equals(name)) {
                return node;
            }
        }
        return null;
    }

    private Map<String, List<String>> populateList(Map<String, List<String>> listMap) {
        listMap.put("Amsterdam", List.of("Haarlem", "Zaanstad", "Amstelveen", "Haarlemmermeer"));
        listMap.put("Rotterdam", List.of("Delft", "Schiedam", "Capelle aan den IJssel"));
        listMap.put("The Hague", List.of("Rotterdam", "Zoetermeer", "Leiden"));
        listMap.put("Utrecht", List.of("Nieuwegein", "Amersfoort", "Zeist"));
        listMap.put("Eindhoven", List.of("Tilburg", "Helmond"));
        listMap.put("Tilburg", List.of("Breda"));
        listMap.put("Groningen", List.of("Assen", "Leeuwarden"));
        listMap.put("Almere", List.of("Lelystad", "Amsterdam"));
        listMap.put("Breda", List.of("Roosendaal"));
        listMap.put("Nijmegen", List.of("Arnhem"));
        listMap.put("Enschede", List.of("Hengelo"));
        listMap.put("Haarlem", List.of("Velsen"));
        listMap.put("Zaanstad", List.of("Purmerend"));
        listMap.put("Amersfoort", List.of("Apeldoorn"));
        listMap.put("Apeldoorn", List.of("Deventer"));
        listMap.put("Haarlemmermeer", List.of("Almere"));
        listMap.put("Den Bosch", List.of("Oss"));
        listMap.put("Zwolle", List.of("Meppel"));
        listMap.put("Zoetermeer", List.of("Gouda"));
        listMap.put("Leiden", List.of("Alphen aan den Rijn"));
        listMap.put("Maastricht", List.of("Sittard-Geleen"));
        listMap.put("Dordrecht", List.of("Breda"));
        listMap.put("Ede", List.of("Barneveld", "Arnhem"));
        listMap.put("Alkmaar", List.of("Hoorn"));
        listMap.put("Emmen", List.of("Hoogeveen"));
        listMap.put("Westland", List.of("Zoetermeer"));
        listMap.put("Venlo", List.of("Roermond"));
        listMap.put("Deventer", List.of("Zwolle"));
        listMap.put("Sittard-Geleen", List.of("Weert"));
        listMap.put("Hilversum", List.of("Amstelveen"));
        listMap.put("Amstelveen", List.of("Amsterdam"));
        listMap.put("Nissewaard", List.of("Schiedam"));
        listMap.put("Purmerend", List.of("Hoorn"));
        listMap.put("Schiedam", List.of("Vlaardingen"));
        listMap.put("Leeuwarden", List.of("Heerenveen"));
        listMap.put("Alphen aan den Rijn", List.of("Gouda"));
        listMap.put("Bergen op Zoom", List.of("Roosendaal"));
        listMap.put("Capelle aan den IJssel", List.of("Roosendaal"));
        listMap.put("Veenendaal", List.of("Ede"));
        listMap.put("Nieuwegein", List.of("Leeuwarden"));
        listMap.put("Kerkrade", List.of("Maastricht"));
        listMap.put("Hoogeveen", List.of("Zwolle", "Meppel"));
        return listMap;
    }
}
