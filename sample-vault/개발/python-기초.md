---
tags: [python, 개발, 기초]
---

# Python 기초 정리

## 변수와 타입

```python
name = "Alice"
age = 30
pi = 3.14
is_active = True
```

## 리스트와 딕셔너리

```python
fruits = ["apple", "banana", "cherry"]
person = {"name": "Alice", "age": 30}
```

## 함수 정의

```python
def greet(name: str) -> str:
    return f"Hello, {name}!"

print(greet("World"))
```

## 조건문과 반복문

```python
for fruit in fruits:
    if fruit == "banana":
        print("Found banana!")
        break
```

## 관련 노트

- [[kotlin-coroutines]] — 비동기 처리 비교
- [[git-명령어]] — 개발 도구 모음
