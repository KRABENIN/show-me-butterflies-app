# ── Stage 1: Build Angular app ─────────────────────────────────────────────
FROM node:20-alpine AS builder

WORKDIR /app

# Install dependencies first (layer-cached unless package files change)
COPY package.json package-lock.json ./
RUN npm ci --prefer-offline

# Copy source and build for production
COPY . .
RUN npm run build -- --configuration production

# ── Stage 2: Serve with nginx ──────────────────────────────────────────────
FROM nginx:1.27-alpine

# Remove the default nginx config
RUN rm /etc/nginx/conf.d/default.conf

# Copy our custom nginx config
COPY nginx.conf /etc/nginx/conf.d/app.conf

# Angular 17+ application builder outputs to dist/<name>/browser/
COPY --from=builder /app/dist/mo-butterfly-frontend/browser /usr/share/nginx/html

# Verify the index.html exists (fails the build early if Angular output path changed)
RUN test -f /usr/share/nginx/html/index.html

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
