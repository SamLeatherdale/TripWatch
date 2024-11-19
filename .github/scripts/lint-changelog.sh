#!/bin/bash
set -euo pipefail

version_file="gradle/libs.versions.toml"
changelog_dir="fastlane/metadata/android/en-AU/changelogs"

check_changelog() {
  local version_code_name=$1

  local version_code
  version_code=$(grep "$version_code_name" $version_file | cut -d '"' -f2)
  
  local changelog_file="${changelog_dir}/${version_code}.txt"
  if [ -f "$changelog_file" ]; then
    echo "Changelog file $changelog_file exists."
  else
    echo "Changelog file $changelog_file does not exist."
    exit 1
  fi
}

check_changelog "phoneVersionCode"
check_changelog "wearVersionCode"
