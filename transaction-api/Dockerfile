FROM ghcr.io/graalvm/native-image-community:21-ol9 AS builder
WORKDIR /home/app

COPY target/classes /home/app/classes
COPY target/dependency/* /home/app/libs/
COPY target/graalvm-reachability-metadat[a] /home/app/graalvm-reachability-metadata
COPY target/nativ[e]/generated /home/app/
COPY target/*.args /home/app/graalvm-native-image.args
RUN native-image @/home/app/graalvm-native-image.args -H:Class=com.github.eutkin.sakuga.Application -H:Name=application -cp "/home/app/libs/*:/home/app/classes/"

FROM cgr.dev/chainguard/wolfi-base:latest
COPY --from=builder /home/app/application /app/application

ENTRYPOINT ["/app/application"]
