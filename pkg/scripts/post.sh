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
available(){
 if [ -e "$1" ] || [ -L "$1" ]; then
  owned "$1" "$2" || { echo "AA DPI: existing path conflict: $1"; return 1; }
 fi
}
ensure(){
 if owned "$1" "$2"; then return 0; fi
 ln -s "$2" "$1" || return 1
 if ! owned "$1" "$2"; then
  [ ! -L "$1" ] || rm -f "$1"
  return 1
 fi
}
remove_owned(){
 if owned "$1" "$2"; then rm -f "$1"; fi
}
if [ -L "$dir" ]; then echo "AA DPI: unexpected symlink at $dir"; exit 1; fi
 [ -d "$dir" ] || { echo "AA DPI: missing Improved settings directory"; exit 1; }
 available "$aa" "$app/d" && available "$cpfile" "$app/c" || exit 1
 newaa=1
 if owned "$aa" "$app/d"; then newaa=0; fi
 ensure "$aa" "$app/d" || { echo "AA DPI: cannot create Android Auto link"; exit 1; }
 if ! ensure "$cpfile" "$app/c"; then
  if [ "$newaa" = 1 ]; then remove_owned "$aa" "$app/d"; fi
  echo "AA DPI: cannot create CarPlay link"; exit 1
 fi
exit 0
