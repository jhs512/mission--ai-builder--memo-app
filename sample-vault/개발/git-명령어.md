---
tags: [git, 개발, 도구]
---

# Git 자주 쓰는 명령어

## 기본

```bash
git status
git add .
git commit -m "message"
git push origin main
```

## 브랜치

```bash
git branch feat/new-feature
git checkout feat/new-feature
git checkout -b feat/new-feature   # 생성 + 이동 동시
git branch -d feat/new-feature     # 브랜치 삭제
```

## 되돌리기

```bash
git restore .              # 스테이지 전 변경 취소
git reset HEAD~1           # 마지막 커밋 취소 (변경은 유지)
git reset --hard HEAD~1    # 마지막 커밋 + 변경 모두 취소
```

## 로그

```bash
git log --oneline -10
git log --graph --all --oneline
```
