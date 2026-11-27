1. Extract into the root of your repo (overwrites .github/workflows/build.yml and main.yml).
2. In GitHub, open .github/workflows/ and make sure NO other workflow file still says gradle-version: 9.2.1
   (delete any extra workflow you don't need, otherwise it keeps failing).
3. Commit and push.
