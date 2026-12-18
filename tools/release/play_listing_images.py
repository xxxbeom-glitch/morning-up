"""기본 스토어 등록정보(ko-KR)의 휴대전화 스크린샷과 앱 아이콘을 바꾼다.

쓰는 법:
  python tools/release/play_listing_images.py show                 # 지금 올라간 이미지 목록만 봄
  python tools/release/play_listing_images.py prepare DIR          # 수정본(edit)에 넣고 저장하지 않음, editId 출력
  python tools/release/play_listing_images.py commit EDIT_ID       # 사용자 오케이 뒤에만: 저장(검토 자동 제출 안 함)

DIR 안: screenshot-1.png ~ screenshot-6.png(이 순서대로), app-icon-512.png
키: ~/.irna-signing/play-service-account.json (저장소에 넣지 않음)
"""
import pathlib
import sys

from google.oauth2 import service_account
from googleapiclient.discovery import build
from googleapiclient.http import MediaFileUpload

PACKAGE = "com.lumian.irnaclock"
LANG = "ko-KR"
KEY = pathlib.Path.home() / ".irna-signing/play-service-account.json"


def api():
    creds = service_account.Credentials.from_service_account_file(
        str(KEY), scopes=["https://www.googleapis.com/auth/androidpublisher"]
    )
    return build("androidpublisher", "v3", credentials=creds, cache_discovery=False).edits()


def listing(edits, edit_id):
    for t in ("icon", "phoneScreenshots"):
        r = edits.images().list(packageName=PACKAGE, editId=edit_id, language=LANG, imageType=t).execute()
        imgs = r.get("images", [])
        print(f"{t}: {len(imgs)}장")
        for i, im in enumerate(imgs, 1):
            print(f"  {i}. id={im.get('id')} sha256={im.get('sha256', '')[:16]}")


def main() -> int:
    cmd = sys.argv[1]
    edits = api()
    if cmd == "show":
        eid = edits.insert(packageName=PACKAGE, body={}).execute()["id"]
        listing(edits, eid)
        edits.delete(packageName=PACKAGE, editId=eid).execute()
        return 0
    if cmd == "prepare":
        d = pathlib.Path(sys.argv[2])
        eid = edits.insert(packageName=PACKAGE, body={}).execute()["id"]
        edits.images().deleteall(packageName=PACKAGE, editId=eid, language=LANG, imageType="phoneScreenshots").execute()
        for i in range(1, 7):
            edits.images().upload(
                packageName=PACKAGE, editId=eid, language=LANG, imageType="phoneScreenshots",
                media_body=MediaFileUpload(str(d / f"screenshot-{i}.png"), mimetype="image/png"),
            ).execute()
        edits.images().deleteall(packageName=PACKAGE, editId=eid, language=LANG, imageType="icon").execute()
        edits.images().upload(
            packageName=PACKAGE, editId=eid, language=LANG, imageType="icon",
            media_body=MediaFileUpload(str(d / "app-icon-512.png"), mimetype="image/png"),
        ).execute()
        listing(edits, eid)
        print(f"EDIT_ID={eid}  (아직 저장 안 함)")
        return 0
    if cmd == "commit":
        eid = sys.argv[2]
        edits.validate(packageName=PACKAGE, editId=eid).execute()
        r = edits.commit(packageName=PACKAGE, editId=eid, changesNotSentForReview=True).execute()
        print("저장함:", r.get("id"))
        return 0
    print(__doc__)
    return 1


if __name__ == "__main__":
    sys.exit(main())
