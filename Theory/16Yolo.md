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

> FastAPI에서 영상을 웹으로 보내는 가장 단순한 방법은 MJPEG이다. OpenCV `VideoCapture`가 읽은 프레임을 JPEG로 인코딩해 제너레이터로 계속 내보내고, 응답을 `multipart/x-mixed-replace` 형식의 `StreamingResponse`로 만들면 브라우저의 `<img>` 태그가 프레임을 이어서 그린다. `/init`은 이 태그가 든 HTML을, `/video_feed`는 스트림을 돌려준다.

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

> YOLO(You Only Look Once)는 이미지를 한 번만 신경망에 통과시켜 객체의 위치(바운딩 박스)와 종류를 동시에 찾는 탐지 모델이다. 속도가 빨라 영상 실시간 처리에 쓴다. `ultralytics` 패키지의 `YOLO("yolov8n.pt")`로 가장 작은 모델(n)을 읽고, `model(frame)`의 결과에 `plot()`을 호출하면 박스와 이름이 그려진 프레임을 얻는다. 모델은 처음 요청할 때 한 번만 읽어 전역에 두고 재사용한다.

<br>

| 모델 | 특징 |
| --- | --- |
| yolov8n | 가장 작고 빠름(정확도 낮음) |
| yolov8s, m, l, x | 클수록 정확하고 느림 |

<br>

- 예제 코드: [Y02 main.py](../Y02AddYolo/main.py)

---

### 관심 영역(ROI)

> 영상 전체가 아니라 특정 구역만 감시하려면 관심 영역(ROI, Region Of Interest)을 다각형 꼭짓점 목록으로 정한다. Y03은 `POST /set_zone`으로 꼭짓점 좌표를 받아 전역 변수에 보관하고, 프레임마다 YOLO 탐지 결과의 위치가 그 영역 안에 있는지 비교해 화면에 표시한다. 영역은 요청으로 언제든 통째로 교체되므로 프레임을 처리할 때는 현재 값을 지역 변수로 한 번 잡아 쓴다.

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

> 세그멘테이션은 객체를 네모 박스가 아니라 픽셀 단위 영역으로 구분하는 작업이다. 직접 라벨링한 데이터로 학습하면 가중치 파일(`best.pt`)이 만들어지고 `YOLO("best.pt")`로 읽어 쓴다. Y04는 학습한 모델로 영역을 분할해 화면에 그린다.

<br>

| 구분 | 출력 |
| --- | --- |
| 탐지(detect) | 박스 + 클래스 |
| 세그멘테이션(segment) | 픽셀 마스크 + 클래스 |

<br>

- 예제 코드: [Y04 main.py](../Y04Segmentation/main.py)

---

### 영역 이탈 판별

> Y05는 세그멘테이션 결과가 미리 정의한 영역(라벨)을 얼마나 벗어났는지 계산한다. 라벨 파일은 한 줄이 `클래스번호 x1 y1 x2 y2 ...` 이고 좌표는 0~1로 정규화되어 있다. 해상도를 곱해 픽셀 좌표로 바꾸고 `cv2.fillPoly`로 영역 마스크를 만든 뒤 `이탈 비율 = (전체 면적 - 영역 안 면적) / 전체 면적`을 구한다. 클래스 이름은 `data.yaml`의 `names`에서 읽고, 마스크는 해상도마다 같으므로 한 번 만들어 캐시한다.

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

> 각 프로젝트에는 `Dockerfile`, `docker-compose.yml`, `requirements.txt`가 있다. 파이썬 이미지에 OpenCV(headless), ultralytics, FastAPI, uvicorn을 설치하고 `uvicorn main:app`으로 서버를 띄운다. 스트림 주소(`STREAM_URL`)는 본인이 접근 가능한 영상 주소로 바꿔 사용한다. 주소에 계정 정보가 들어가는 경우 코드에 직접 적지 않고 환경변수로 받는 편이 안전하다.

<br>

- 예제 코드: [Dockerfile](../Y05SegmentationDetection/Dockerfile), [compose 파일](../Y05SegmentationDetection/docker-compose.yml), [requirements](../Y05SegmentationDetection/requirements.txt)
