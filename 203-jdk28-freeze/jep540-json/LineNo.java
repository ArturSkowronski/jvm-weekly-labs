import jdk.incubator.json.*;
void main() {
    try { Json.parse("{\n  \"providers\": [],\n  \"providers\": []\n}"); }
    catch (JsonParseException e) { IO.println(e.getMessage()); }
}
