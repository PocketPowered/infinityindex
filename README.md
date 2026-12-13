Infinity Index is a Multiplatform comic-book explorer powered by [Comic Vine](https://comicvine.gamespot.com/api/). It browses issues, volumes, characters, creators, and story arcs, including issue significance and story-arc reading paths where Comic Vine has the necessary data.

The app is currently listed on the [Play Store here](https://play.google.com/store/apps/details?id=com.wongislandd.infinityindex&hl=en_US)

## Catalog backend

Android, Apple, desktop and web builds use the public endpoint in `catalog.url` unless overridden with `COMIC_VINE_PROXY_URL`. Run `python3 scripts/check_catalog.py` to check browsing, details, search pagination and the Pages origin.

The `infinity-index` Supabase Edge Function shares an existing project. Only the function and the private `infinity_index` schema belong to this repository. Apply only this application's migration and deploy only this function. Never reset the shared project or prune unrelated functions. Set `INFINITY_INDEX_COMIC_VINE_KEY` in the Edge Function secrets dashboard. Project secrets are visible to other functions in the same project. Comic Vine permits non-commercial use only.

The publishable path key grants catalog access only. It is visible in the clients and cannot prevent copying. Server-side controls validate parameters, limit each resource to 180 upstream requests per rolling hour, and cache results for ten minutes in 128 bounded slots. The cache uses hashed request paths. Expired entries are ignored until overwritten.

## Development and release

Use JDK 17 and Android SDK 36. To run a local proxy, set `COMIC_VINE_API_KEY` on the Ktor server and start `./gradlew :server:run`. Set the client override to `http://localhost:8080/api/` or `http://10.0.2.2:8080/api/` on an Android emulator. A local web build needs the matching `COMIC_VINE_WEB_ORIGIN` on that server.

Sign the Android bundle with the existing Play upload key. Include `composeApp/google-services.json` to enable Firebase. For Pages, select GitHub Actions as the source and set the repository variable `COMIC_VINE_PROXY_URL` to the HTTPS endpoint. Publishing requires passing builds and live catalog checks.

<h1>Android</h1>

| ![Character Details](https://github.com/user-attachments/assets/9d5b5306-8f83-4347-8931-7af29dd20910) | ![Series Details](https://github.com/user-attachments/assets/e59d6b8e-62df-495c-8f58-2930dd570262) | ![Related Page](https://github.com/user-attachments/assets/aadf52f3-b78b-41f3-90c6-263e608cc47a) |
|:-----------------------------------------------------:|:-------------------------------------------------:|:-------------------------------------------------:|
| ![Listing Page](https://github.com/user-attachments/assets/602466b5-38e2-4b7a-9e88-b0180dfd68e6) | ![Home](https://github.com/user-attachments/assets/3035700a-aeee-47be-b07b-21515975d915) | ![Events Page](https://github.com/user-attachments/assets/30f64c00-3213-4660-a7df-cbfdba9cab50) |
| ![Event Details](https://github.com/user-attachments/assets/a9dbcddc-daf5-4a53-88ce-ce658d04739e) | ![Events](https://github.com/user-attachments/assets/a579dbd8-7392-4190-a70c-600ac43328f0) | ![Dark Mode Listing](https://github.com/user-attachments/assets/d42f5c99-afe4-4fb2-86e7-5f0b18d1bbf2) |
| ![Creators Page](https://github.com/user-attachments/assets/8c8d7c7a-b9b8-4e0b-bc8f-89e21f692ecb) | ![Creator Page](https://github.com/user-attachments/assets/3f80a6e6-e435-4321-a550-ac20149fc9a6) | ![Comics List](https://github.com/user-attachments/assets/049e8b2a-dfd8-4335-9c68-9ec13dcc892e) |
| ![Comic Page](https://github.com/user-attachments/assets/28f58717-31bb-4958-8a1a-83a1fc9f1e8c) | ![Comic Details](https://github.com/user-attachments/assets/79a9eb7f-921d-4f20-a23c-8e655248ed96) | ![Comic Details 2](https://github.com/user-attachments/assets/e8f59a9e-bece-44e1-ac3d-61bedd8e26e9) |




<h1>iOS</h1>

| ![Simulator Screenshot 1](https://github.com/user-attachments/assets/0f8d1c79-89f8-4df2-a8fd-4f566829af71) | ![Simulator Screenshot 5](https://github.com/user-attachments/assets/e57f1f61-953e-497f-818e-33841de70256) | ![Simulator Screenshot 3](https://github.com/user-attachments/assets/3c53e47d-14b4-42ac-9ec5-1aef6a633f18) |
|:--------------------------------------------------------:|:--------------------------------------------------------:|:--------------------------------------------------------:|
| ![Simulator Screenshot 4](https://github.com/user-attachments/assets/c9374e6a-776e-4dc3-8fe2-ee7f21c5631d) | | |

<h1>Web</h1>

[Check it out here!](https://pocketpowered.github.io/infinityindex/)

| ![Arc 2025-01-31 12 45 20](https://github.com/user-attachments/assets/9e1d3cc4-1d78-43ac-9322-6b313616a108) | ![Arc 2025-01-31 12 45 27](https://github.com/user-attachments/assets/25823ae7-5aa9-4eaa-a74f-4f27045aaafd) |
|:---------------------------------------------------:|:---------------------------------------------------:|


<h1>Desktop</h1>

| ![Capture 1](https://github.com/user-attachments/assets/ec230af4-e511-4646-aa70-b25d5d3bb378) | ![Capture 2](https://github.com/user-attachments/assets/7464eed2-d793-42d9-884b-0fe93cbf15b2) |
|:---------------------------------------------------:|:---------------------------------------------------:|
