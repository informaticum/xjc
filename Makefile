#!/usr/bin/make -f

.DEFAULT_GOAL := build
.PHONY: help scan clean build coverage doc install bundle release rebase push git

# The settings of all maven runs (instead of the personal ones), which allow Maven Central only
MAVEN_SETTINGS := $(CURDIR)/maven-settings.xml

# The key to sign the released artifacts with
GPG_KEYNAME ?= FA327F13415EDECE3165321539C57878EC1B23C5

# The folder within the password store (see https://www.passwordstore.org/) that contains the user token of the Central Portal
CENTRAL_TOKEN ?= maven-central

# https://www.thapaliya.com/en/writings/well-documented-makefiles/
help: ## Shows this help including list of targets
	@awk 'BEGIN {FS = ":.*##"; printf "Usage: make \033[36m<target>\033[0m\n\nTargets:\n"} /^[a-zA-Z0-9_-]+:.*?##/ { printf "  \033[36m%-10s\033[0m %s\n", $$1, $$2 }' $(MAKEFILE_LIST)

rebase: ## Updates git database and pulls all missing commits for current git branch
	@git fetch --all --prune
	@git pull --rebase

push: ## Pushes current git branch incl. git tags
	@git push --follow-tags

git: rebase push ## Executes target 'rebase' followed by target 'push'

clean: ## Runs maven clean
	@mvn --no-transfer-progress --settings "$(MAVEN_SETTINGS)" --offline clean

scan: ## Scans for plugin/property updates
	@mvn --no-transfer-progress --settings "$(MAVEN_SETTINGS)" --update-snapshots versions:display-plugin-updates versions:display-property-updates

build: ## Runs maven build (no install, no deploy)
	@mvn --no-transfer-progress --settings "$(MAVEN_SETTINGS)" clean verify

coverage: ## Runs maven build incl. code coverage report (see target/site/jacoco/) and check
	@mvn --no-transfer-progress --settings "$(MAVEN_SETTINGS)" clean verify --define coverage

doc: ## Runs maven build incl. site goal (no install, no deploy)
	@mvn --no-transfer-progress --settings "$(MAVEN_SETTINGS)" clean verify site

install: ## Runs maven install (into local .m2 folder) (no deploy)
	@mvn --no-transfer-progress --settings "$(MAVEN_SETTINGS)" clean install

# The bundle is built within a copy of the last commit, because it needs the release version (snapshots are not bundled).
# Nothing is installed, otherwise an unpublished release would be found within the local .m2 folder. Finally, the GPG agent forgets
# the passphrase (see "release").
bundle: clean ## Runs maven release build incl. GPG signing for the last commit but without any upload (see target/bundle/)
	@mkdir -p target/bundle
	@git archive HEAD | tar -x -C target/bundle
	@cd target/bundle && mvn --no-transfer-progress --settings "$(MAVEN_SETTINGS)" \
	     build-helper:parse-version \
	     versions:set --define newVersion=$$\{parsedVersion.majorVersion\}.$$\{parsedVersion.minorVersion\}.$$\{parsedVersion.incrementalVersion\} \
	                  --define generateBackupPoms=false
	@trap 'gpgconf --reload gpg-agent' EXIT INT TERM; \
	 cd target/bundle && mvn --no-transfer-progress --settings "$(MAVEN_SETTINGS)" clean deploy \
	     --define skipUpload=true \
	     --define maven.install.skip=true \
	     --define gpg.keyname=$(GPG_KEYNAME)
	@echo "Bundle: target/bundle/target/central-publishing/central-bundle.zip"

# The user token is decrypted by the password store and handed over to this maven run only. Finally (even if the run fails or gets
# interrupted), the GPG agent forgets the passphrase, so that nobody can use the key any further without entering it again.
release: ## Runs maven release incl. GPG signing and upload to the Central Portal (to be published there manually)
	@trap 'gpgconf --reload gpg-agent' EXIT INT TERM; \
	 CENTRAL_USERNAME="$$(pass show "$(CENTRAL_TOKEN)/mcr-user")" && \
	 CENTRAL_PASSWORD="$$(pass show "$(CENTRAL_TOKEN)/mcr-token")" && \
	 export CENTRAL_USERNAME CENTRAL_PASSWORD && \
	 mvn --no-transfer-progress --settings "$(MAVEN_SETTINGS)" \
	     clean \
	     build-helper:parse-version \
	     release:prepare --define resume=false \
	                     --define tag=$$\{parsedVersion.majorVersion\}.$$\{parsedVersion.minorVersion\}.$$\{parsedVersion.incrementalVersion\} \
	                     --define releaseVersion=$$\{parsedVersion.majorVersion\}.$$\{parsedVersion.minorVersion\}.$$\{parsedVersion.incrementalVersion\} \
	                     --define preparationGoals="clean deploy" \
	                     --define arguments="--no-transfer-progress --define gpg.keyname=$(GPG_KEYNAME)" \
	                     --define developmentVersion=$$\{parsedVersion.majorVersion\}.$$\{parsedVersion.minorVersion\}.$$\{parsedVersion.nextIncrementalVersion\}-SNAPSHOT \
	                     --define pushChanges=false \
	     release:clean

