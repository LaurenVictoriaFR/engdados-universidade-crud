// mongo_setup.js
// Uso: mongosh "mongodb://USUARIO:SENHA@HOST:27017/universidade" mongo_setup.js
// Cria curso, vinculo, projeto, plano e contadores (validadores + índices)
// e carrega os dados do dump universidade-dump-engdados.sql.

const d = db.getSiblingDB("universidade");
const I = NumberInt;
const idInt = { bsonType: ["int", "long"] };

["curso", "vinculo", "projeto", "plano", "contadores"].forEach(n => d.getCollection(n).drop());

const opts = (schema) => ({
  validator: { $jsonSchema: schema },
  validationLevel: "strict",
  validationAction: "error"
});

// ---------- curso (SERIAL idCurso -> _id) ----------
d.createCollection("curso", opts({
  bsonType: "object",
  required: ["_id", "nome", "turno"],                       // PK + NOT NULL
  properties: {
    _id: idInt,                                              // idCurso
    nome: { bsonType: "string", maxLength: 100 },
    grau: { enum: ["Bacharelado", "Licenciatura Plena", null] },
    turno: { enum: ["Matutino", "Vespertino", "Noturno", "Turno Indefinido"] },
    campus: { bsonType: ["string", "null"], maxLength: 100 },
    nivel: { enum: ["Graduação", "Mestrado", "Doutorado", "Lato", null] }
  }
}));
d.curso.createIndex({ nome: 1, turno: 1, campus: 1, nivel: 1 }, { unique: true, name: "uq_curso" });

// ---------- vinculo (SERIAL idVinculo -> _id) ----------
d.createCollection("vinculo", opts({
  bsonType: "object",
  required: ["_id"],
  properties: {
    _id: idInt,                                              // idVinculo
    mat_estudante: { bsonType: ["string", "null"], maxLength: 7 },   // FK estudante (validar na aplicação)
    curso: { bsonType: ["int", "long", "null"] },                    // FK curso._id (validar na aplicação)
    data_entrada: { bsonType: ["date", "null"] },
    status: { enum: ["Ativo", "Cancelada", "Formando", "Graduado", null] },
    data_saida: { bsonType: ["date", "null"] }
  }
}));
d.vinculo.createIndex({ mat_estudante: 1 });
d.vinculo.createIndex({ curso: 1 });

// ---------- projeto ----------
d.createCollection("projeto", opts({
  bsonType: "object",
  required: ["_id"],
  properties: {
    _id: idInt,                                              // id_projeto
    descricao: { bsonType: ["string", "null"] }
  }
}));

// ---------- plano (PK composta: mat_estudante + ano) ----------
d.createCollection("plano", opts({
  bsonType: "object",
  required: ["mat_estudante", "ano"],                        // colunas da PK
  properties: {
    id_projeto: { bsonType: ["int", "long", "null"] },       // FK projeto._id
    mat_professor: { bsonType: ["string", "null"], maxLength: 7 },   // FK professor
    mat_estudante: { bsonType: "string", maxLength: 7 },             // FK estudante
    ano: { bsonType: ["int", "long"] }
  }
}));
d.plano.createIndex({ mat_estudante: 1, ano: 1 }, { unique: true, name: "pk_plano" });
d.plano.createIndex({ id_projeto: 1 });
d.plano.createIndex({ mat_professor: 1 });

// ---------- contadores (substituem SERIAL) ----------
d.contadores.insertMany([
  { _id: "curso", seq: I(5) },
  { _id: "vinculo", seq: I(13) },
  { _id: "projeto", seq: I(5) }
]);

// ---------- carga ----------
d.curso.insertMany([
  [1, "Ciência da Computação", "Bacharelado", "Vespertino", "São Cristóvão", "Graduação"],
  [2, "Sistemas de Informação", "Bacharelado", "Noturno", "São Cristóvão", "Graduação"],
  [3, "Sistemas de Informação", "Bacharelado", "Matutino", "Itabaiana", "Graduação"],
  [4, "Engenharia de Computação", "Bacharelado", "Vespertino", "São Cristóvão", "Graduação"],
  [5, "Inteligência Artificial", "Bacharelado", "Vespertino", "São Cristóvão", "Graduação"]
].map(([id, nome, grau, turno, campus, nivel]) => ({ _id: I(id), nome, grau, turno, campus, nivel })));

d.vinculo.insertMany([
  [1, "E101", 3], [2, "E102", 2], [3, "E103", 1], [4, "E104", 4], [5, "E105", 1],
  [6, "E106", 1], [7, "E107", 1], [8, "E108", 5], [9, "E109", 1], [10, "E110", 5],
  [11, "E111", 4], [12, "E112", 2], [13, "E113", 2]
].map(([id, mat, curso]) => ({
  _id: I(id), mat_estudante: mat, curso: I(curso),
  data_entrada: null, status: "Ativo", data_saida: null
})));

d.projeto.insertMany([1, 2, 3, 4, 5].map(id => ({ _id: I(id), descricao: `Projeto ${id}` })));

d.plano.insertMany([
  [1, "P100", "E103", 2018], [2, "P200", "E105", 2018], [3, "P300", "E106", 2018],
  [4, "P500", "E107", 2018], [5, "P600", "E108", 2018], [1, "P100", "E109", 2018]
].map(([proj, prof, est, ano]) => ({
  id_projeto: I(proj), mat_professor: prof, mat_estudante: est, ano: I(ano)
})));

print("curso:", d.curso.countDocuments(), "| vinculo:", d.vinculo.countDocuments(),
      "| projeto:", d.projeto.countDocuments(), "| plano:", d.plano.countDocuments());
