# TSK-453: sounds/ringtones/newsounds 46곡(파일 이름 '묶음_곡이름.mp3')을 앱 알람음으로 넣어요.
# 저장소 맨 위에서 실행: python tools/sound/import_newsounds.py
# ogg Vorbis q4(약 128kbps, 원본 mp3 192kbps)로 줄여요. ogg는 반복 재생 때 이음새 틈이 없어요.
import glob, os, subprocess
SRC = "sounds/ringtones/newsounds"
DST = "core/alarm/src/main/res/raw"
# 피그마 S5 묶음 순서와 id 앞부분.
GROUPS = [("기본벨", "bell"), ("라우럴", "laurel"), ("뮤지컬", "musical"), ("신나는", "upbeat"),
          ("오케스트라", "orchestra"), ("재즈", "jazz"), ("크리스마스", "christmas"), ("평온한", "calm"), ("힙합", "hiphop")]

def songs():
    out = []
    for ko, key in GROUPS:
        files = sorted(f for f in os.listdir(SRC) if f.startswith(ko + "_") and f.endswith(".mp3"))
        for i, f in enumerate(files, 1):
            out.append((key, f"{key}_{i}", f[len(ko) + 1:-4], f))
    return out

if __name__ == "__main__":
    for key, sid, name, f in songs():
        dst = f"{DST}/ringtone_{sid}.ogg"
        subprocess.run(["ffmpeg", "-v", "error", "-y", "-i", f"{SRC}/{f}", "-t", "30", "-map_metadata", "-1",
                        "-c:a", "libvorbis", "-q:a", "4", dst], check=True)
        print(sid, name, os.path.getsize(dst))
