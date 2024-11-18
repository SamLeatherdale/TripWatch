#!/bin/bash
version_file="gradle/libs.versions.toml"
changelog_dir="fastlane/metadata/android/en-AU/changelogs"

run_fastlane() {
  local lane=$1
  local version_code_name=$2

  local version_code
  version_code=$(grep "$version_code_name" $version_file | cut -d '"' -f2)
  local changes
  changes=$(git diff HEAD~1 -- $version_file | grep -E "$version_code_name")

  if [ -n "$changes" ]; then
    echo "Changes found to $version_code_name: $version_code"

    local changelog_file="${changelog_dir}/${version_code}.txt"
    if [ -f "$changelog_file" ]; then
      echo "Changelog file $changelog_file exists."

      export VERSION_CODE=$version_code
      bundle exec fastlane "$lane"
      if [ $? -eq 1 ]; then
        exit 1
      fi
    else
      echo "Changelog file $changelog_file does not exist."
      exit 1
    fi
  else
    echo "No changes found to $version_code_name."
  fi
}

run_fastlane "internal" "phoneVersionCode"
run_fastlane "internalWear" "wearVersionCode"