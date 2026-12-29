# GenAI-generated API Test Case Draft (review before use)
Prompt used: “For this Student CRUD REST API, propose positive, negative and boundary tests with expected HTTP status and assertions. Do not assume behavior not documented.”

| ID | Method / path | Test | Expected |
|---|---|---|---|
| API-01 | POST /api/students | Valid name/email/marks | 201 and response contains generated ID |
| API-02 | POST /api/students | Reuse existing email | 409 duplicate email |
| API-03 | GET /api/students | No students created | 200 and empty JSON array |
| API-04 | GET /api/students/1 | Existing ID | 200 and matching student |
| API-05 | GET /api/students/999 | Unknown ID | 404 and error message |
| API-06 | PUT /api/students/1 | Update existing student | 200 and updated values |
| API-07 | PUT /api/students/999 | Update missing ID | 404 |
| API-08 | PUT /api/students/1 | Email used by another student | 409 |
| API-09 | DELETE /api/students/1 | Delete existing ID | 204 no response body |
| API-10 | DELETE /api/students/999 | Delete missing ID | 404 |
| API-11 | POST /api/students | Missing email/name/marks | Current demo has no Bean Validation; add validation to expect 400 |
| API-12 | POST /api/students | Marks less than 0 or above 100 | Current demo has no marks validation; add rule to expect 400 |

GenAI suggestions are drafts, not verified tests. Check actual API behavior and update the test suite before reporting results.
