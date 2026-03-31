# AGENTS.md

## Cursor Cloud specific instructions

### Repository overview

This repository stores **Groovy validation scripts** as JSON files across feature branches. Each JSON file contains:
- `script`: A Groovy validation script (string)
- `testCases`: An array of test cases with `caseName`, `inputData`, and `expectedErrors`

The `main` branch contains only a `README.md`. All validation scripts live on individual feature branches (e.g. `cursor/carrier-field-validation-*`, `cursor/groovy-domain-*`, etc.).

### Runtime requirements

- **Java 21** (pre-installed in the VM)
- **Groovy 4.0.x** via SDKMAN (`~/.sdkman/`). Source SDKMAN before using Groovy:
  ```
  source "$HOME/.sdkman/bin/sdkman-init.sh"
  ```

### Running validation scripts

1. Extract a JSON file from a feature branch:
   ```
   git show <branch>:<filename>.json > /tmp/validation.json
   ```
2. Extract the Groovy script:
   ```
   jq -r '.script' /tmp/validation.json > /tmp/script.groovy
   ```
3. Run the script with test cases using a test runner (see below).

### Test runner

To run the embedded test cases against a validation script, use a Groovy test runner that:
1. Parses the JSON file
2. Evaluates the `script` field via `GroovyShell`
3. Calls `validate(inputData)` for each test case
4. Compares the result against `expectedErrors`

Example test runner pattern:
```groovy
import groovy.json.JsonSlurper
def json = new JsonSlurper().parseText(new File(args[0]).text)
def shell = new GroovyShell()
def scriptObj = shell.parse(json.script)
json.testCases.each { tc ->
    def result = scriptObj.validate(tc.inputData as Map)
    assert result == (tc.expectedErrors as Map) : "FAIL: ${tc.caseName}"
}
```

### Known quirks

- Some scripts on older branches have regex escaping issues (e.g. `"^[a-zA-Z0-9-]+$"` with smart quotes). These are pre-existing issues in the repo, not environment problems.
- The `jq` utility is available system-wide for JSON manipulation.
