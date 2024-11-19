#!/bin/bash
set -euo pipefail

version_file="gradle/libs.versions.toml"

run_fastlane() {
  local lane=$1
  local version_code_name=$2

  local version_code
  version_code=$(grep "$version_code_name" $version_file | cut -d '"' -f2)

  export VERSION_CODE=$version_code
  bundle exec fastlane "$lane"
}

run_fastlane "internalPhone" "phoneVersionCode"
run_fastlane "internalWear" "wearVersionCode"
