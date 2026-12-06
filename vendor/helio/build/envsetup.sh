helio() {
    local device="$1"
    local variant="${2:-userdebug}"
    if [ -z "$device" ]; then
        echo "usage: helio <codename> [user|userdebug|eng]"
        return 1
    fi
    export HELIO_GMS_VARIANT="vanilla"
    lunch "helio_${device}-${variant}" || breakfast "$device"
    mka bacon
}
