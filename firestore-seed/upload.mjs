// Sube los JSON de esta carpeta a Firestore, SUSTITUYENDO lo que haya en cada colección.
//
// Uso (desde la carpeta firestore-seed):
//   1. Firebase Console → Configuración del proyecto → Cuentas de servicio →
//      "Generar nueva clave privada". Guarda el archivo aquí como serviceAccount.json
//      (está en .gitignore: NUNCA lo subas a GitHub).
//   2. npm install
//   3. node upload.mjs riddles songLyrics      (o sin argumentos para subir todas)
//
// Cada objeto del JSON es un documento. Los campos que empiezan por "_" (p. ej. _comentario) no se suben.

import { readFileSync } from "node:fs";
import { initializeApp, cert } from "firebase-admin/app";
import { getFirestore } from "firebase-admin/firestore";

const ALL = ["riddles", "songLyrics", "countryPhotos", "chessPuzzles", "series", "triviaQuestions"];
const collections = process.argv.length > 2 ? process.argv.slice(2) : ALL;

const here = (file) => new URL(file, import.meta.url);
initializeApp({ credential: cert(JSON.parse(readFileSync(here("serviceAccount.json"), "utf8"))) });
const db = getFirestore();

for (const name of collections) {
  if (!ALL.includes(name)) throw new Error(`Colección desconocida: ${name}`);
  const docs = JSON.parse(readFileSync(here(`${name}.json`), "utf8")).map((doc) =>
    Object.fromEntries(Object.entries(doc).filter(([key]) => !key.startsWith("_"))),
  );

  const writer = db.bulkWriter();
  const old = await db.collection(name).listDocuments();
  old.forEach((ref) => writer.delete(ref));
  docs.forEach((doc) => writer.create(db.collection(name).doc(), doc));
  await writer.close();

  console.log(`${name}: borrados ${old.length}, subidos ${docs.length}`);
}
