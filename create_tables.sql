-- ============================================================
-- F1 Database - CREATE TABLE Statements
-- Server: uranium.cs.umanitoba.ca  |  Database: cs338003
-- ============================================================

-- Drop tables in reverse dependency order (safe re-run)
IF OBJECT_ID('sprint_results', 'U') IS NOT NULL DROP TABLE sprint_results;
IF OBJECT_ID('lap_times',      'U') IS NOT NULL DROP TABLE lap_times;
IF OBJECT_ID('pit_stops',      'U') IS NOT NULL DROP TABLE pit_stops;
IF OBJECT_ID('qualifying',     'U') IS NOT NULL DROP TABLE qualifying;
IF OBJECT_ID('results',        'U') IS NOT NULL DROP TABLE results;
IF OBJECT_ID('races',          'U') IS NOT NULL DROP TABLE races;
IF OBJECT_ID('constructors',   'U') IS NOT NULL DROP TABLE constructors;
IF OBJECT_ID('drivers',        'U') IS NOT NULL DROP TABLE drivers;
IF OBJECT_ID('circuits',       'U') IS NOT NULL DROP TABLE circuits;
IF OBJECT_ID('status',         'U') IS NOT NULL DROP TABLE status;

-- ------------------------------------------------------------
CREATE TABLE circuits (
    circuitId   INT           PRIMARY KEY,
    name        VARCHAR(100)  NOT NULL,
    location    VARCHAR(100),
    country     VARCHAR(100),
    lat         FLOAT,
    lng         FLOAT,
    alt         INT
);

-- ------------------------------------------------------------
CREATE TABLE constructors (
    constructorId  INT          PRIMARY KEY,
    constructorRef VARCHAR(50)  NOT NULL,
    name           VARCHAR(100) NOT NULL,
    nationality    VARCHAR(50)
);

-- ------------------------------------------------------------
CREATE TABLE drivers (
    driverId     INT          PRIMARY KEY,
    code         VARCHAR(3),
    forename     VARCHAR(50)  NOT NULL,
    surname      VARCHAR(50)  NOT NULL,
    dob          DATE,
    nationality  VARCHAR(50)
);

-- ------------------------------------------------------------
CREATE TABLE status (
    statusId    INT          PRIMARY KEY,
    statusText  VARCHAR(100) NOT NULL
);

-- ------------------------------------------------------------
CREATE TABLE races (
    raceId     INT          PRIMARY KEY,
    year       INT          NOT NULL,
    round      INT          NOT NULL,
    circuitId  INT          NOT NULL REFERENCES circuits(circuitId),
    name       VARCHAR(100) NOT NULL,
    date       DATE,
    time       VARCHAR(10)
);

-- ------------------------------------------------------------
CREATE TABLE results (
    resultId        INT           PRIMARY KEY,
    raceId          INT           NOT NULL REFERENCES races(raceId),
    driverId        INT           NOT NULL REFERENCES drivers(driverId),
    constructorId   INT           NOT NULL REFERENCES constructors(constructorId),
    number          INT,
    grid            INT,
    position        INT,
    positionText    VARCHAR(5),
    positionOrder   INT,
    points          FLOAT,
    laps            INT,
    time            VARCHAR(20),
    milliseconds    BIGINT,
    fastestLap      INT,
    rank            INT,
    fastestLapTime  VARCHAR(20),
    fastestLapSpeed VARCHAR(10),
    statusId        INT           REFERENCES status(statusId)
);

-- ------------------------------------------------------------
CREATE TABLE qualifying (
    qualifyId      INT  PRIMARY KEY,
    raceId         INT  NOT NULL REFERENCES races(raceId),
    driverId       INT  NOT NULL REFERENCES drivers(driverId),
    constructorId  INT  NOT NULL REFERENCES constructors(constructorId),
    number         INT,
    position       INT,
    q1             VARCHAR(10),
    q2             VARCHAR(10),
    q3             VARCHAR(10)
);

-- ------------------------------------------------------------
CREATE TABLE pit_stops (
    raceId        INT           NOT NULL REFERENCES races(raceId),
    driverId      INT           NOT NULL REFERENCES drivers(driverId),
    stop          INT           NOT NULL,
    lap           INT,
    time          VARCHAR(20),
    milliseconds  BIGINT,
    PRIMARY KEY (raceId, driverId, stop)
);

-- ------------------------------------------------------------
CREATE TABLE lap_times (
    raceId        INT    NOT NULL REFERENCES races(raceId),
    driverId      INT    NOT NULL REFERENCES drivers(driverId),
    lap           INT    NOT NULL,
    position      INT,
    time          VARCHAR(20),
    milliseconds  BIGINT,
    PRIMARY KEY (raceId, driverId, lap)
);

-- ------------------------------------------------------------
CREATE TABLE sprint_results (
    resultId       INT           PRIMARY KEY,
    raceId         INT           NOT NULL REFERENCES races(raceId),
    driverId       INT           NOT NULL REFERENCES drivers(driverId),
    constructorId  INT           NOT NULL REFERENCES constructors(constructorId),
    number         INT,
    grid           INT,
    position       INT,
    positionText   VARCHAR(5),
    positionOrder  INT,
    points         FLOAT,
    laps           INT,
    time           VARCHAR(20),
    milliseconds   BIGINT,
    fastestLap     INT,
    fastestLapTime VARCHAR(20),
    statusId       INT           REFERENCES status(statusId)
);
