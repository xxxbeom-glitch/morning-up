"""출시판 AAB를 플레이 콘솔 트랙에 올린다.

쓰는 법:
  python tools/release/play_upload.py                      # 내부 테스트에 올림
  python tools/release/play_upload.py --track alpha        # 비공개 테스트
  python tools/release/play_upload.py --notes "고친 것 한 줄"

키: ~/.irna-signing/play-service-account.json (저장소에 넣지 않음)
서비스 계정: play-upload@irna-play-upload.iam.gserviceaccount.com
권한: 플레이 콘솔 '사용자 및 권한'에서 이르나 '앱을 테스트 트랙으로 출시'만 줌. 프로덕션 권한 없음.
"""
import argparse
import pathlib
import sys

from google.oauth2 import service_account
from googleapiclient.discovery import build
from googleapiclient.http import MediaFileUpload

PACKAGE = "com.lumian.irnaclock"
ROOT = pathlib.Path(__file__).resolve().parents[2]
DEFAULT_AAB = ROOT / "app/build/outputs/bundle/release/app-release.aab"
DEFAULT_KEY = pathlib.Path.home() / ".irna-signing/play-service-account.json"


def main() -> int:
    p = argparse.ArgumentParser()
    p.add_argument("--track", default="internal")
    p.add_argument("--aab", default=str(DEFAULT_AAB))
    p.add_argument("--key", default=str(DEFAULT_KEY))
    p.add_argument("--notes", default="")
    p.add_argument("--status", default="completed", help="completed 또는 draft")
    a = p.parse_args()

    creds = service_account.Credentials.from_service_account_file(
        a.key, scopes=["https://www.googleapis.com/auth/androidpublisher"]
    )
    api = build("androidpublisher", "v3", credentials=creds, cache_discovery=False)
    edits = api.edits()

    edit_id = edits.insert(packageName=PACKAGE, body={}).execute()["id"]
    media = MediaFileUpload(a.aab, mimetype="application/octet-stream", resumable=True)
    bundle = edits.bundles().upload(packageName=PACKAGE, editId=edit_id, media_body=media).execute()
    vc = bundle["versionCode"]
    print(f"올림: versionCode {vc}")

    release = {"versionCodes": [str(vc)], "status": a.status}
    if a.notes:
        release["releaseNotes"] = [{"language": "ko-KR", "text": a.notes}]
    edits.tracks().update(
        packageName=PACKAGE, editId=edit_id, track=a.track, body={"track": a.track, "releases": [release]}
    ).execute()
    edits.commit(packageName=PACKAGE, editId=edit_id).execute()
    print(f"트랙 {a.track}에 versionCode {vc} ({a.status}) 반영 끝")
    return 0


if __name__ == "__main__":
    sys.exit(main())
