# YOLO

- [영상 스트리밍](#영상-스트리밍)
- [YOLO 객체 탐지](#yolo-객체-탐지)
- [관심 영역(ROI)](#관심-영역roi)
- [세그멘테이션](#세그멘테이션)
- [영역 이탈 판별](#영역-이탈-판별)
- [실행 환경](#실행-환경)

<br>

---

### 영상 스트리밍

> MJPEG는 프레임을 JPEG로 계속 보내는 영상 전송 방식이다.

`StreamingResponse`(`multipart/x-mixed-replace`)를 `<img>`가 이어 그린다. `/init`은 HTML, `/video_feed`는 스트림이다.

<br>

| 요소 | 역할 |
| --- | --- |
| `cv2.VideoCapture(주소)` | 파일, RTSP, HLS(m3u8) 스트림 읽기 |
| `cap.read()` | 프레임 한 장과 성공 여부 반환 |
| `cv2.imencode('.jpg', frame)` | 프레임을 JPEG 바이트로 변환 |
| `StreamingResponse` | 제너레이터 결과를 계속 전송 |

<br>

- 예제 코드: [Y01 main.py](../Y01FastApiOpenCv/main.py), [샘플 영상](../Y01FastApiOpenCv/example.avi)

---

### YOLO 객체 탐지

> YOLO는 이미지를 한 번 통과시켜 객체의 위치와 종류를 찾는 모델이다.

`YOLO("yolov8n.pt")`를 한 번 읽어 두고 `model(frame)` 결과를 `plot()`으로 그린다.

<br>

| 모델 | 특징 |
| --- | --- |
| yolov8n | 가장 작고 빠름(정확도 낮음) |
| yolov8s, m, l, x | 클수록 정확하고 느림 |

<br>

- 예제 코드: [Y02 main.py](../Y02AddYolo/main.py)

---

### 관심 영역(ROI)

> 관심 영역(ROI)은 감시할 구역을 다각형 좌표로 정한 것이다.

`POST /set_zone`으로 좌표를 받아 탐지 위치가 안에 있는지 비교한다.

<br>

| 요소 | 역할 |
| --- | --- |
| `/set_zone` | 영역 꼭짓점(points)을 JSON으로 설정 |
| `zone` | 현재 감시 영역을 담은 전역 변수 |
| 프레임 처리 | 영역을 그리고 영역 안 객체만 강조 |
| 재연결 | 스트림이 끊기면 재시도 횟수를 세어 다시 연결 |

<br>

- 예제 코드: [Y03 main.py](../Y03AreaDetection/main.py)

---

### 세그멘테이션

> 세그멘테이션은 객체를 픽셀 영역으로 구분한다.

학습한 `best.pt`를 `YOLO("best.pt")`로 읽어 쓴다.

<br>

| 구분 | 출력 |
| --- | --- |
| 탐지(detect) | 박스 + 클래스 |
| 세그멘테이션(segment) | 픽셀 마스크 + 클래스 |

<br>

- 예제 코드: [Y04 main.py](../Y04Segmentation/main.py)

---

### 영역 이탈 판별

> Y05는 세그멘테이션 영역이 정해 둔 라벨을 벗어난 비율을 계산한다.

1. 0~1 좌표 라벨에 해상도를 곱함
2. `cv2.fillPoly`로 마스크 생성(캐시)
3. `(전체 - 영역 안) / 전체`

클래스 이름은 `data.yaml`의 `names`다.

<br>

| 이탈 비율 | 판정 |
| --- | --- |
| 10% 미만 | 정상 |
| 30% 미만 | 경고 |
| 30% 이상 | 위험 |

<br>

- 예제 코드: [Y05 main.py](../Y05SegmentationDetection/main.py), [학습 가중치](../Y05SegmentationDetection/best.pt)

---

### 실행 환경

> 각 프로젝트는 Docker Compose로 `uvicorn main:app`을 띄운다.

`STREAM_URL`은 본인 주소로 바꾸고, 계정이 있으면 환경변수로 받는다.

<br>

- 예제 코드: [Dockerfile](../Y05SegmentationDetection/Dockerfile), [compose 파일](../Y05SegmentationDetection/docker-compose.yml), [requirements](../Y05SegmentationDetection/requirements.txt)
