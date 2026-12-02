# ChargeGuardian — Automotive Intelligence / Browser Lab

**Offline, stationary research demonstration · r3 core v0.4.0**

This independent browser interface uses 1,212 precomputed Kotlin outputs (12 synthetic events × 101 integer SoC values). It is not an Android/Pleos emulator screenshot, real-time routing system, or SDK integration. Results are independent snapshots; native revision hysteresis and the offline assurance research modules are not implemented by this browser interface. No real vehicle data or navigation commands are used.

## Runtime gallery

![Dark overview — normal fixture](screenshots/01-overview-dark.png)

![Evidence — primary occupied](screenshots/02-evidence.png)

![Policy comparison](screenshots/03-comparison.png)

![White overview](screenshots/04-overview-white.png)

[Mobile high-contrast screenshot](screenshots/05-mobile-contrast.png)

## Run locally

Open `index.html` in a browser, or run `python3 -m http.server 8080` from this folder and open `http://localhost:8080`. No external API, credentials, or additional packages are required for the demo itself.

## Reproduce the dataset

From the repository root, with Kotlin CLI and JDK installed:

```sh
kotlinc pleos-portfolio-r3/core/src/main/kotlin/com/chargeguardian/core/*.kt browser-demo/tools/ExportDemo.kt -include-runtime -d /tmp/cg-export.jar
java -cp /tmp/cg-export.jar com.chargeguardian.core.ExportDemo > /tmp/cg-export.json
python3 -c 'import json; from pathlib import Path; d=json.loads(Path("/tmp/cg-export.json").read_text()); Path("browser-demo/data.js").write_text("window.CG_DATA = "+json.dumps(d,ensure_ascii=False,separators=(",",":"),allow_nan=False)+";\n",encoding="utf-8")'
```

`SOURCE_CORE.sha256` records the input Kotlin sources used to generate the results (paths are relative to the r3 project). Compare with `cd pleos-portfolio-r3 && shasum -a 256 -c ../browser-demo/SOURCE_CORE.sha256`.

## Verification

See [browser smoke-test record](BROWSER_TEST_RESULTS.txt). The test script inlines the exact CSS and JS into Chromium for rendering in the test environment; it does not test a deployed website. Run with `python3 -m pip install playwright`, `python3 -m playwright install chromium`, then `python3 tools/test_browser.py` from this directory. Actual Android compilation and Pleos emulator acceptance remain separate and unverified.
