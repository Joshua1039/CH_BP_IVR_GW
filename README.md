#  BP Server

> **Spring Boot 기반 게이트웨이 서버**
> IVR 기본 기능, TTS, ESP-r 연동, 전문처리 제공



##  BP 신영 개발 PC 경로

-  C:\IVR\
-  C:\IVR\eclipse\jdk-11
-  C:\IVR\eclipse\eclipse-jee-2023-12-R-win32-x86_64\eclipse
-  C:\IVR\workspaces\
-  C:\IVR\logs
-  ./conf (상대경로)


---
##  Features
-  **JSON 기반 전문 파라미터 관리** 
-  **추가 내용을 작성하세요**

---

# 이클립스에서 Git 레포지토리 연동 방법

## 1️. Git Perspective 활성화  
- `Window` → `Perspective` → `Open Perspective` → `Other...` → `Git` → `Git Repositories` 선택  
- **Git Repositories** 뷰가 나타나야 합니다.  

![Git Repositories 열기](./ReadmeImg/gitConnection1.png)


---

## 2️. Git Repositories 로컬PC에 가져오기



- `Git Repositories` 뷰에서 **Clone a Git Repository** 클릭 또는 아래 빨간색으로 표시한 메뉴 클릭  
![Git Repositories 추가](./ReadmeImg/gitConnection3.png)
![Git Repositories View](./ReadmeImg/gitConnection7.png)

- Clone URL 클릭 후 진행  
![Git Repositories View](./ReadmeImg/gitConnection9.png)


- 원격 저장소 URL 및 인증 정보 입력 (`http://172.27.4.84:3000/gitadmin/SY_IVR_Server`)  
![Git Repositories View](./ReadmeImg/gitConnection8.png)

- Git Repositories 프로젝트를 정상적으로 가져오면 아래 사진과 같이 나옵니다.  
![Git Repositories View](./ReadmeImg/gitConnection2.png)

---

## 3️. Git Repositories 에서 가져온 프로젝트를 이클립스에 Import  
- **Import Existing Projects** 선택하여 클론된 프로젝트를 이클립스에 추가  
- 프로젝트가 Git과 연동된 상태에서 개발 가능  

![Git 프로젝트 가져오기](./ReadmeImg/gitConnection4.png)

---

## 4️. 변경 사항 커밋 & 푸시  
- 수정된 파일은 아래 사진과 같이 파일명 앞에 '>' 가 붙음  
- 파일 오른쪽 마우스 클릭 후 `Team` → `Commit Message` 클릭 후 **Commit and Push** 클릭  

![Git Commit & Push](./ReadmeImg/gitConnection5.png)
![Git Commit & Push](./ReadmeImg/gitConnection6.png)

---



### git 규칙
-  **git push 명령어를 통해 repository에 업로드 하기 전에 git pull 로 최신 소스코드를 동기화 시켜야합니다.** 
-  **commit 을 할 때에는 업데이트 내용을 간단히 작성해야 합니다.**








# 서비스별 JSON 규격

##  ESP-r XML 가져오기

### Method : POST

### 요청 URL
- **Websocket Connection  (xml 파일에 맞춰서 요청데이터 수정 후 전송)**  
  `http://127.0.0.1:8080/getxmldata/{FileName}`


### 요청 (Request)
```json
{
	"header":{
		"ani":"01075761807",
		"dnis":"1300",
		"ucid":"abc101010101"
	},
	"요청 데이터"
}
```

### 응답 (Response)
```json
{
	"header": {
        	"ani": "01075761807",
        	"dnis": "1300",
        	"ucid": "abc101010101",
        	"resultCode": "SUCCESS",
        	"resultMessage": "성공"
	},
	"응답 데이터"
}
```

## XML 파일 업데이트 후 메모리에 반영

### Method : GET

### 요청 URL
- **ESP-r XML**  
  `http://127.0.0.1:8080/setmemory/ERS/{xmlName}`
- **IVRCONFIG**  
  `http://127.0.0.1:8080/setmemory/IVRCONFIG`
- **소켓 연동 규격**  
  `http://127.0.0.1:8080/setmemory/message/{messageName}`


### 요청 (Request)
```json
요청 본문 없음.
```
### 응답 (Response)
```json
success
fail
```




## Local PC에 git repository 연동 방법


```bash
$ git clone http://172.27.4.84:3000/gitadmin/SY_IVR_Server
```

```bash
$ cd BP_server
```



## Local PC에서 업데이트 한 소스코드를 git repository 업로드 방법 (이클립스에서 받는 것으로 대체)

최신 소스코드 동기화
```bash
$ git pull origin master
```

변경 사항 추가
```bash
$ git add .
```

변경 사항 커밋
```bash
$ git commit -m "업데이트 내용 간단히 작성"
```

원격 저장소에 푸시
```bash
$ git push origin master
```


## IVR GW WEB 관리 화면 테스트 진행


## README.md 수정 날짜
2026.05.06

