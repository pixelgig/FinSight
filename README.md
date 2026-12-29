# FinSight

An offline Android finance app for tracking spending, accounts, bills and budgets. Import bank statements, review SMS suggestions and organize transactions with custom rules.

[Download the Android preview](https://github.com/pixelgig/FinSight/raw/main/downloads/FinSight.apk)

## Getting started

Open **Settings → Automatic tracking** to choose a scan period. SMS access is optional. Use **Import statement** to preview records from a PDF, CSV or Excel file. Check account types and transfers before accepting the import.

Choose **Glass** or **Paper** in **Settings → Appearance**. The eye control hides balances. Tap the spending comparison to expand its chart.

## Build

Use JDK 21, Android SDK 37.1 and Android Build Tools 36.0.0. Set JAVA_HOME and ANDROID_HOME and run the following from the repository root.

```sh
./gradlew :app:assembleFdroidDebug
bash finsight-tests/run.sh
```

The preview uses the Android debug signing configuration. Each development environment generates its own key. Direct network access is disabled, including model downloads and external AI connections.

## License

[AGPL-3.0](LICENSE) · [Copyright and attribution](NOTICE.md)
