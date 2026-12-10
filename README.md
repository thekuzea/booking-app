### Mongo DB Setup

Start MongoDB container with help of command:
```shell
docker run -d --name mongo-rs -p 27017:27017 mongo:7 --replSet rs0 --bind_ip_all
```

Once container is launched, execute command to initiate replica:
```shell
docker exec mongo-rs mongosh --eval "rs.initiate()"
```
