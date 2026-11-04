package burp.opsjwt.utils;

public class JsonFormatter {
    public static String format(String json) {
        if (json == null || json.trim().isEmpty()) {
            return "";
        }
        
        StringBuilder formatted = new StringBuilder();
        int indentLevel = 0;
        boolean inQuotes = false;
        boolean isEscaped = false;
        
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            
            if (isEscaped) {
                formatted.append(c);
                isEscaped = false;
                continue;
            }
            
            if (c == '\\') {
                formatted.append(c);
                isEscaped = true;
                continue;
            }
            
            if (c == '"') {
                formatted.append(c);
                inQuotes = !inQuotes;
                continue;
            }
            
            if (inQuotes) {
                formatted.append(c);
                continue;
            }
            
            if (c == '{' || c == '[') {
                formatted.append(c);
                formatted.append("\n");
                indentLevel++;
                appendIndent(formatted, indentLevel);
            } else if (c == '}' || c == ']') {
                formatted.append("\n");
                indentLevel--;
                appendIndent(formatted, indentLevel);
                formatted.append(c);
            } else if (c == ',') {
                formatted.append(c);
                formatted.append("\n");
                appendIndent(formatted, indentLevel);
            } else if (c == ':') {
                formatted.append(c);
                formatted.append(" ");
            } else if (!Character.isWhitespace(c)) {
                formatted.append(c);
            }
        }
        
        return formatted.toString().trim();
    }
    
    private static void appendIndent(StringBuilder sb, int count) {
        for (int i = 0; i < count; i++) {
            sb.append("  ");
        }
    }
}
