CREATE TABLE formation (
   id   VARCHAR(50) PRIMARY KEY,
   name VARCHAR(100) NOT NULL
);

CREATE TABLE student (
     id            VARCHAR(50) PRIMARY KEY,
     name          VARCHAR(100) NOT NULL,
     moyenne       FLOAT CHECK (moyenne BETWEEN 0 AND 20),
     formation_id  VARCHAR(50),
     CONSTRAINT fk_formation
         FOREIGN KEY (formation_id)
             REFERENCES formation(id)
             ON DELETE SET NULL
             ON UPDATE CASCADE
);
