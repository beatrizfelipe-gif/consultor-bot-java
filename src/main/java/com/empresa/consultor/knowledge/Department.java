package com.empresa.consultor.knowledge;

public enum Department {

    ITOPS("ITOps", ":computer:", "#185FA5"),
    DP("DP", ":busts_in_silhouette:", "#0F6E56"),
    JURIDICO("Jurídico", ":scales:", "#854F0B");

    private final String displayName;
    private final String emoji;
    private final String slackColor;

    Department(String displayName, String emoji, String slackColor) {
        this.displayName = displayName;
        this.emoji = emoji;
        this.slackColor = slackColor;
    }

    public String getDisplayName() { return displayName; }
    public String getEmoji()       { return emoji; }
    public String getSlackColor()  { return slackColor; }

    public static Department fromString(String value) {
        return switch (value.trim().toLowerCase()) {
            case "dp"       -> DP;
            case "juridico" -> JURIDICO;
            default         -> ITOPS;
        };
    }
}
