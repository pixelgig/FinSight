#!/bin/bash
set -eu
dir=$(mktemp -d)
src=app/src/main/java/com/pennywiseai/tracker
javac -d "$dir" "$src"/presentation/unrecognized/{SmsHint,BankHints}.java "$src"/data/statement/SavingsRows.java finsight-tests/Smoke.java
java -cp "$dir" Smoke
