#!/system/bin/sh
# The paths are fixed so a cached patch and a re-port select the same files.
# Do not resolve the target: the app creates it only on first Apply.
dir=/data/nemesis/epp
app=/data/data/kr.aa.d/files
aa="$dir/settingA"
cpfile="$dir/settingC"
owned(){
 [ -L "$1" ] || return 1
 if command -v readlink >/dev/null 2>&1; then
  [ "$(readlink "$1" 2>/dev/null)" = "$2" ] && return 0
 fi
 info=$(ls -l "$1" 2>/dev/null) || return 1
 case "$info" in *" -> $2") return 0;; esac
 return 1
}
remove_owned(){
 if owned "$1" "$2"; then rm -f "$1"; fi
}
if [ -L "$dir" ]; then echo "AA DPI: unexpected symlink at $dir"; exit 1; fi
 remove_owned "$aa" "$app/d" || exit 1
 remove_owned "$cpfile" "$app/c" || exit 1
exit 0
