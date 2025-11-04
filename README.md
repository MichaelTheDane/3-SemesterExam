# Candidate Matcher Application
*By: Michael Schönemann-Paul*  
**Date**: 4/11-2025

## To run:
create a file called "requests.http"  
in the file, insert the following:
```
### 1) Login
POST http://localhost:8081/api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```
Run it and copy the token given.

Then insert the following, pasting in the token given in the prior step:
```
### 2) Call secured endpoint
GET http://localhost:8081/api/candidates
Authorization: Bearer Token-given-goes-here
```

## Unfinished:
Testing resulted in major issues, and has been ommited as a seperate part.
Only US-7 should be unsolved.

## Overview
The project consists of controllers which manage the URI-requests,  
they use the DAOs to access the data, the data is pulled from the 
database and translated into entities using the mapper services.  
The DTOs are for easily transfering data in the system between entities and JSON.  
To make sure the DataBase has data to handle, there is the Populator for generating entities,
and the DbPopulator for inserting entities in the DataBase.  
To handle user authorization there is the Jwt- and SecurityConfig, along
with the AuthController. These take in login information and generate identifyable
tokens to authorize access to the data.  
To access the additional external API, has been made the SkillStats files, 
which access and communicate with the given API to get additional information.

The whole project is managed through HibernateConfig and using the Spring Framework.