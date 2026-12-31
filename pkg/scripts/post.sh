#!/system/bin/sh
# The patched Android Auto / CarPlay code reads /data/nemesis/epp/aadpi.{aa,cp}; point those at the app's files.
D=/data/nemesis/epp
[ -d "$D" ] || { mkdir -p "$D" && chmod 755 "$D"; }
for l in aa:d cp:c; do
    rm -f "$D/aadpi.${l%%:*}"
    ln -s "/data/data/kr.aa.d/files/${l#*:}" "$D/aadpi.${l%%:*}" || echo "aa.dpi: could not link $D/aadpi.${l%%:*}"
done
exit 0
