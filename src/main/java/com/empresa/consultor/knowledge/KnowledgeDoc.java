package com.empresa.consultor.knowledge;

public record KnowledgeDoc(String title, String content) {

    public boolean matches(String query) {
        String combined = (title + " " + content).toLowerCase();
        String[] words   = query.toLowerCase().split("\\s+");
        for (String word : words) {
            if (word.length() > 3 && combined.contains(word)) return true;
        }
        return false;
    }

    public String toContext() {
        return "[" + title + "]\n" + content;
    }
}
