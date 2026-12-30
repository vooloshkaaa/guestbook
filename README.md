# Книга відгуків (Maven + Jetty 11 + H2)

- JDK: 21, Maven: 3.9+ (вкажіть свої версії з `mvn -v`)
- Запуск: `mvn jetty:run`, далі http://localhost:8080/
- БД: `jdbc:h2:file:./data/guest;AUTO_SERVER=TRUE`, файл `./data/guest.mv.db`
- `GET /comments`: JSON-список, нові зверху (200)
- `POST /comments` (`author`, `text`): 204, 400 або 500
