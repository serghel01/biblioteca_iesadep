# Biblioteca IESADEP - Full project ready for Render

## Deploy on Render
1. Push repository to GitHub
2. Create a new Web Service in Render -> Connect your repo -> Environment: Docker
3. Add environment variable FIREBASE_CREDENTIALS_JSON with the JSON content of your Firebase service account
4. Deploy

## Local build (optional)
- Frontend: cd frontend && npm install && npm run build
- Backend: cd backend && mvn -B -DskipTests clean package && java -jar target/*.jar
