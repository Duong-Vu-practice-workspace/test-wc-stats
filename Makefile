.PHONY: build push up down logs

build:
	docker compose build

push:
	docker compose push

up:
	docker compose up -d

down:
	docker compose down

logs:
	docker compose logs -f
