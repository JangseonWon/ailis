# FROM node:10
FROM node:22-alpine as build

# update and install dependency
#RUN apk update && apk upgrade
#RUN apk add git

# create app directory
WORKDIR /app

# app dependencies
# 컨테이너 내부로 package.json 파일들을 복사
COPY package*.json yarn.lock ./

# cache 제거
RUN yarn cache clean

# package.json 및 package-lock.json 파일에 명시된 의존성 패키지들을 설치
# lockfile을 유지하여 install 하도록 수정
RUN yarn install --frozen-lockfile

# Docker를 build할때 개발 모드 구분용 환경 변수를 명시함
ARG ENV_MODE

# 호스트 머신의 현재 디렉토리 파일들을 컨테이너 내부로 전부 복사
COPY . ./

# 디버깅용 로그
RUN echo "ENV_MODE=${ENV_MODE}" && echo "=== .env.production 내용 ===" && cat .env.${ENV_MODE} || echo ".env.${ENV_MODE} 파일 없음!"

# 구축 환경에 따라 env 변수를 다르게 가져가야 하는 경우 환경 변수를 이용해서 env를 구분해준다.
COPY .env.$ENV_MODE ./.env.production

RUN echo "=== 최종 .env.production ===" && cat .env.production

# 빌드에 불필요한 env 파일 제거 (Vite가 잘못된 파일을 로드하지 않도록)
RUN rm -f .env .env.dev .env.dev-gcgn .env.prod-gcgn .env.local

# build
RUN yarn build

# prod environment
FROM nginx:stable-alpine

# 이전 빌드 단계에서 빌드한 결과물을 /usr/share/nginx/html 으로 복사한다.
COPY --from=build /app/dist /usr/share/nginx/html

# 기본 nginx 설정 파일을 삭제한다. (custom 설정과 충돌 방지)
RUN rm /etc/nginx/conf.d/default.conf

# custom 설정파일을 컨테이너 내부로 복사한다.
COPY nginx/nginx.conf /etc/nginx/conf.d

# 컨테이너의 3000번 포트를 열어준다.
EXPOSE 3000

# nginx 서버를 실행하고 백그라운드로 동작하도록 한다.
CMD ["nginx", "-g", "daemon off;"]
