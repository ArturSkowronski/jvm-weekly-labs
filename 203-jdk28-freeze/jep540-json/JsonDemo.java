import jdk.incubator.json.*;
import java.nio.file.*;

void main() throws Exception {
    JsonValue root = Json.parse(Files.readString(Path.of("sample.json")));
    IO.println("type of root: " + root.getClass().getInterfaces()[0].getSimpleName());
    if (root instanceof JsonObject o) IO.println("keys: " + o.asMap().keySet().size());

    String[] cases = {
        "{\"a\":1,\"a\":2}",
        "345.6",
        "1.8E309",
        "123.0",
        "2147483648",
        "[1, 2, 3,]",
        "{ // comment\n \"a\": 1 }"
    };
    for (String c : cases) {
        try {
            JsonValue v = Json.parse(c);
            String extra = "";
            if (v instanceof JsonNumber) {
                try { extra = " asInt=" + v.asInt(); } catch (JsonValueException e) { extra = " asInt -> " + e.getMessage(); }
                try { extra += " asDouble=" + v.asDouble(); } catch (JsonValueException e) { extra += " asDouble -> " + e.getMessage(); }
            }
            IO.println("OK    " + c.replace("\n", "\\n") + " -> " + v + extra);
        } catch (JsonParseException e) {
            IO.println("PARSE " + c.replace("\n", "\\n") + " -> " + e.getMessage());
        }
    }
}
