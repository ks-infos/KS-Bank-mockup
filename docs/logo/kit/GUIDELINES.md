# KS銀行 — 로고 사용 가이드 (간이판)

## 1. 로고

- **아이디어**: KS 그룹 로고의 30° 접힘 마크를 노란 동전 위에 올렸다. 맡긴 돈을 KS가 지킨다는 뜻이다. 그룹 로고와 같은 구조라서 한 가족으로 읽힌다.
- **두 가지 버전**
  - **기본 (Coin Fold)**: 노란 동전 + 짙은 회색·흰색 면. 흰 배경과 밝은 배경에 쓴다.
  - **반전 (Night Coin)**: 짙은 동전 + 흰색·노란 면. 어두운 배경과 다크 모드에 쓴다.
- **조합**: 가로형(기본) · 세로형 · 심볼만 · 글자(워드마크)만

## 2. 파일 (`docs/logo/kit/`)

| 용도 | 파일 |
|---|---|
| 기본 심볼 | `master/ks-bank-symbol.svg` |
| 반전 심볼 | `master/ks-bank-symbol-dark.svg` |
| 작은 크기용 심볼 (32px 이하) | `master/ks-bank-symbol-small.svg`, `master/ks-bank-symbol-dark-small.svg` |
| 단색 심볼 (면을 뚫어 낸 형태) | `master/ks-bank-symbol-black.svg` · `-white.svg` · `-yellow.svg` |
| 가로형 | `master/ks-bank-horizontal.svg` · `-dark.svg`(어두운 배경) · `-black.svg` · `-white.svg` |
| 세로형 | `master/ks-bank-stacked.svg` · `-dark.svg` · `-black.svg` · `-white.svg` |
| 워드마크 | `master/ks-bank-wordmark.svg` · `-white.svg` · `-black.svg` |
| 웹·앱 아이콘 | `web/` (favicon.ico/svg, apple-touch-icon, icon-192/512, maskable-512, site.webmanifest, head-snippet.html) |
| 프레젠테이션 보드 | `board/board.html`, `board/slides/*.png` |

모든 SVG 는 글자까지 도형(path)으로 바꿔 두었다. 글꼴이 설치되어 있지 않아도 똑같이 보인다.

## 3. 여백 (Clear space)

로고 사방에 **동전 지름의 1/4** 이상 비워 둔다. 가로형에서 심볼과 글자 사이 간격도 이 값이다. 여백은 로고 크기에 비례한다. 고정된 px 값을 쓰지 않는다.

## 4. 최소 크기

| 버전 | 화면 | 인쇄 |
|---|---|---|
| 가로형 | 폭 120px | 폭 30mm |
| 세로형 | 폭 64px | 폭 16mm |
| 심볼 | 16px (32px 이하는 `-small` 파일) | 6mm |

## 5. 색

| 이름 | HEX | RGB | CMYK (참고) | 별색 (근사) |
|---|---|---|---|---|
| KS Yellow | `#FFCC00` | 255 204 0 | 0 20 100 0 | PANTONE 116 C 근사 |
| KS Charcoal | `#1A1A1A` | 26 26 26 | 0 0 0 90 | PANTONE Neutral Black C 근사 |
| White | `#FFFFFF` | 255 255 255 | 0 0 0 0 | — |

- `#FFCC00` 은 지금 앱(`.logo-mark`)에서 쓰는 노란색 그대로다.
- 노랑 위 짙은 회색의 대비는 약 11.5:1 로 충분하다. **흰 바탕 위 노란 글자는 1.5:1** 이라 읽기 어렵다. 노란색을 글자 색으로 쓰지 않는다.
- CMYK 와 별색 값은 근사치다. 인쇄 전에 인쇄소 교정으로 확정한다.

**허용 배경**
- 기본: 흰색이나 밝은 회색 배경
- 반전: 짙은 회색이나 검정 배경
- 노란 바탕: 앱 아이콘처럼 노란 바탕에서는 동전이 바탕에 녹아들고 접힘 마크만 보인다. 의도된 사용법이다.
- 단색: 흑백 인쇄, 각인, 팩스에 쓴다.
- 사진 위: 차분한 영역에 기본판이나 반전판을 쓴다.

## 6. 글꼴

- 워드마크 "KS銀行": **BIZ UDPGothic Bold** 를 도형으로 바꾼 뒤 자간을 조정했다(K–S 를 좁히고 S–銀 을 벌렸다).
- 같은 글꼴을 Morisawa 가 Google Fonts 에 SIL OFL 1.1 로 배포하고 있어 로고에 쓸 수 있다. 다만 이번 도형은 Windows 에 들어 있는 사본으로 만들었다. 확정 전에 OFL 배포본으로 다시 만들거나, 라이선스를 확인한다.

## 7. 하지 말 것

- 늘리거나 찌그러뜨리기, 회전
- 팔레트 밖의 색 쓰기, 그라데이션·그림자·외곽선 넣기
- 동전과 접힘 마크의 비율·위치 바꾸기, 조합형 안의 간격 바꾸기
- 반전판을 흰 바탕에 쓰기, 기본판을 검정 바탕에 쓰기
- 워드마크를 글꼴로 다시 타이핑하기 (반드시 SVG 파일을 쓴다)
- 그룹 로고의 파란 그라데이션을 은행 로고에 섞기

## 8. 인수인계 메모

- **다시 만들기**: `src/gen.py`(형태 정의), `src/gen_kit.py`(master 생성)
  - 실행: `python -m pip install fonttools` 후 `python src/gen_kit.py master`
  - 웹 아이콘과 보드는 logo-design 스킬의 `export_variants.py` / `presentation_board.py` 로 만들었다.
- **검사**: 모든 master 를 `svg_audit.py` 로 검사했다.
  - 남은 경고 1: 흰 면이 덧칠되어 있다는 경고. 색 디자인상 의도한 것이다.
  - 남은 경고 2: 워드마크 K 의 사선이 134°라는 경고. 글꼴 원래 설계다.
  - 단색판은 면을 실제로 뚫어 냈다(evenodd).
- **남은 일**
  - 상표 검색(J-PlatPat, KIPRIS 등)
  - 글꼴 라이선스 확인
  - 인쇄 색 교정
  - 앱 `.logo-mark` 교체
- **목업**: 보드 목업의 이름·주소(Alex Morgan, ks.com 등)는 도구가 기본으로 넣는 가짜 값이다.
