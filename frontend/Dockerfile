# Build context = ./frontend
FROM node:20-alpine AS build
WORKDIR /app
COPY package.json ./
RUN npm install --no-audit --no-fund
COPY . .
RUN npm run build

FROM nginx:1.27-alpine
# PORT: Render/Cloud Run style platforms inject it; API_HOSTPORT: where the API gateway lives (host:port)
ENV PORT=8080 \
    API_HOSTPORT=api-gateway:9090
COPY nginx.conf.template /etc/nginx/templates/default.conf.template
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 8080
