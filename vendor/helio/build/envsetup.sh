helio() {
    local device="$1"
    local variant="${2:-userdebug}"
    local flavour="${3:-vanilla}"
    if [ -z "$device" ]; then
        echo "usage: helio <codename> [user|userdebug|eng] [vanilla|gapps]"
        return 1
    fi
    export HELIO_GMS_VARIANT="$flavour"
    lunch "helio_${device}-${variant}" || breakfast "$device"
    mka bacon
}
