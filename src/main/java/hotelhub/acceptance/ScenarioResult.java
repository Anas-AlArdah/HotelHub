package hotelhub.acceptance;

public record ScenarioResult(String id, String expected, String actual) {
    public boolean passed() {
        return expected.equals(actual);
    }
}
