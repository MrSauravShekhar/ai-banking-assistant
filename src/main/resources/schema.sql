CREATE EXTENSION IF NOT EXISTS vector;
CREATE TABLE IF NOT EXISTS policy (
  source text NOT NULL, part integer NOT NULL, body text NOT NULL,
  embedding vector(384) NOT NULL, PRIMARY KEY(source,part)
);
