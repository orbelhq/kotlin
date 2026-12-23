#!/bin/sh
# Checks each folder of examples/ as a project of its own: this one, with the files of the example over it. The words
# after the name of the script go to Gradle.
# For the repository orbelhq/kotlin only: a project made from it deletes examples/ and this script.
set -eu

for example in examples/*/; do
	project=$(mktemp -d)
	printf '\n%s\n' "$example"
	git ls-files --cached --others --exclude-standard | grep -v '^examples/' | tar -cf - -T - | tar -xf - -C "$project"
	cp -R "$example." "$project"
	(cd "$project" && ./gradlew --console=plain "$@" orbelCheck)
	rm -rf "$project"
done
