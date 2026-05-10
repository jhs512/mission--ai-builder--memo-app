---
tags: [kotlin, 개발, coroutines, 비동기]
---

# Kotlin Coroutines 정리

## 기본 개념

코루틴은 비동기 코드를 동기 스타일로 작성할 수 있게 해주는 Kotlin의 기능이다.

## launch vs async

```kotlin
// launch: 결과값 없음
val job = scope.launch {
    delay(1000)
    println("Done")
}

// async: 결과값 있음 (Deferred)
val deferred = scope.async {
    delay(1000)
    "result"
}
val result = deferred.await()
```

## Flow

```kotlin
fun countUp(): Flow<Int> = flow {
    for (i in 1..5) {
        delay(500)
        emit(i)
    }
}

scope.launch {
    countUp().collect { value ->
        println(value)
    }
}
```

## StateFlow vs SharedFlow

| | StateFlow | SharedFlow |
|---|---|---|
| 초기값 | 필요 | 불필요 |
| 최신값 유지 | O | 설정 가능 |
| 주 용도 | UI 상태 | 이벤트 |

## 관련 노트

- [[python-기초]] — 다른 언어 비교
