# INSFP TCP Protocol

## 1. Transport

- TCP, UTF-8 text.
- One request per line, terminated by `\n` (or `\r\n`).
- The server sends exactly one response line per request.
- Maximum request length: 8192 characters.

## 2. Request Format

```text
ENTITY|ACTION|PARAMETER_1|PARAMETER_2|...
```

Entity and action are case-insensitive. Parameters keep their order and must not be reordered.

Example:

```text
STAGIAIRE|CREATE|Ahmed|Benali|Male|2003-05-12|Tiaret|0550123456|ahmed@example.com|1
```

## 3. Escaping

Fields are separated by `|`. Use a backslash inside text values:

```text
backslash        -> \\
pipe             -> \|
semicolon        -> \;
newline          -> \n
carriage return  -> \r
```

Example value `Ahmed|Ali` is sent as `Ahmed\|Ali`.

Empty optional values are represented by an empty field:

```text
STAGIAIRE|CREATE|Ahmed|Benali|Male||Tiaret||ahmed@example.com|1
```

## 4. Response Format

### Success with an ID

```text
SUCCESS|CODE|ID
```

Example:

```text
SUCCESS|STAGIAIRE_CREATED|7
```

### Single object

```text
SUCCESS|CODE|FIELD_1|FIELD_2|...
```

Example:

```text
SUCCESS|SPECIALITE_FOUND|1|Cyber Security|CybSec
```

### List

```text
SUCCESS|CODE|COUNT|RECORD_1;RECORD_2;...
```

Each record uses `|` between fields and `;` between records.

Example:

```text
SUCCESS|SPECIALITE_LIST|3|1|Cyber Security|CybSec;2|Bases de Donnees (BDD)|BDD;3|Reseaux Fils et Sans Fils|RFSF
```

An empty list is:

```text
SUCCESS|SPECIALITE_LIST|0
```

### Error

```text
ERROR|ERROR_CODE|MESSAGE
```

Example:

```text
ERROR|INVALID_GROUP|Group with ID 999 does not exist
```

Response text also escapes `\`, `|`, `;`, newline, and carriage return.

## 5. Entity Actions

### SPECIALITE

| Action | Parameters | Response code |
|---|---|---|
| `GET_ALL` | none | `SPECIALITE_LIST` |
| `GET_BY_ID` | `id` | `SPECIALITE_FOUND` |
| `CREATE` | `nom`, `code` | `SPECIALITE_CREATED` |
| `UPDATE` | `id`, `nom`, `code` | `SPECIALITE_UPDATED` |
| `DELETE` | `id` | `SPECIALITE_DELETED` |

Specialite record fields: `id|nom|code`.

### SECTION

| Action | Parameters | Response code |
|---|---|---|
| `GET_ALL` | none | `SECTION_LIST` |
| `GET_BY_ID` | `id` | `SECTION_FOUND` |
| `GET_BY_SPECIALITE` | `specialite_id` | `SECTION_LIST` |
| `CREATE` | `numero`, `specialite_id` | `SECTION_CREATED` |
| `UPDATE` | `id`, `numero`, `specialite_id` | `SECTION_UPDATED` |
| `DELETE` | `id` | `SECTION_DELETED` |

Section record fields: `id|numero|specialite_id`.

### GROUPE

| Action | Parameters | Response code |
|---|---|---|
| `GET_ALL` | none | `GROUPE_LIST` |
| `GET_BY_ID` | `id` | `GROUPE_FOUND` |
| `GET_BY_SECTION` | `section_id` | `GROUPE_LIST` |
| `CREATE` | `nom`, `section_id` | `GROUPE_CREATED` |
| `UPDATE` | `id`, `nom`, `section_id` | `GROUPE_UPDATED` |
| `DELETE` | `id` | `GROUPE_DELETED` |

Group record fields: `id|nom|section_id`.

### STAGIAIRE

| Action | Parameters | Response code |
|---|---|---|
| `GET_ALL` | none | `STAGIAIRE_LIST` |
| `GET_BY_ID` | `id` | `STAGIAIRE_FOUND` |
| `CREATE` | `nom`, `prenom`, `sexe`, `date_naissance`, `adresse`, `telephone`, `email`, `groupe_id` | `STAGIAIRE_CREATED` |
| `UPDATE` | `id`, `nom`, `prenom`, `sexe`, `date_naissance`, `adresse`, `telephone`, `email`, `groupe_id` | `STAGIAIRE_UPDATED` |
| `DELETE` | `id` | `STAGIAIRE_DELETED` |

- Dates use `yyyy-MM-dd`.
- `sexe` accepts `Male` or `Female` (case-insensitive).
- `date_naissance`, `adresse`, `telephone`, and `email` are optional.
- On `CREATE`, `date_inscription` is set by the server to the current date.
- On `UPDATE`, `date_inscription` is preserved.

Trainee record fields:

```text
id|nom|prenom|sexe|date_naissance|adresse|telephone|email|date_inscription|groupe_id|groupe_nom|section_numero|specialite_nom|specialite_code
```

## 6. Protocol Error Codes

| Code | Meaning |
|---|---|
| `MALFORMED_REQUEST` | Empty or structurally invalid request |
| `UNKNOWN_ENTITY` | Entity is not recognized |
| `UNKNOWN_ACTION` | Action is not recognized for the entity |
| `INVALID_PARAMETER` | Wrong parameter count or invalid numeric value |
| `REQUEST_TOO_LONG` | Request exceeds 8192 characters |
| `INTERNAL_ERROR` | Unexpected server error |
| `VALIDATION_ERROR` | Required field missing or invalid length |
| `DATABASE_ERROR` | Database operation failed |
| `DELETE_CONFLICT` | Record is still referenced by child records |
| `SPECIALITE_NOT_FOUND` | Speciality does not exist |
| `DUPLICATE_SPECIALITE` | Speciality name or code already exists |
| `SECTION_NOT_FOUND` | Section does not exist |
| `INVALID_SPECIALITE` | Referenced speciality does not exist |
| `DUPLICATE_SECTION` | Section number already exists for that speciality |
| `GROUPE_NOT_FOUND` | Group does not exist |
| `INVALID_SECTION` | Referenced section does not exist |
| `DUPLICATE_GROUPE` | Group name already exists for that section |
| `STAGIAIRE_NOT_FOUND` | Trainee does not exist |
| `INVALID_GROUP` | Referenced group does not exist |
| `INVALID_SEXE` | Gender is not Male or Female |
| `INVALID_DATE` | Date is missing, invalid, or in the future |
| `INVALID_EMAIL` | Email format is invalid |

## 7. Example Session

```text
SPECIALITE|GET_ALL
SUCCESS|SPECIALITE_LIST|3|1|Cyber Security|CybSec;2|Bases de Donnees (BDD)|BDD;3|Reseaux Fils et Sans Fils|RFSF

SECTION|GET_BY_SPECIALITE|1
SUCCESS|SECTION_LIST|3|1|1|1;2|2|1;3|3|1

GROUPE|GET_BY_SECTION|1
SUCCESS|GROUPE_LIST|3|1|Groupe 01|1;2|Groupe 02|1;3|Groupe 03|1

STAGIAIRE|CREATE|Ahmed|Benali|Male|2003-05-12|Tiaret|0550123456|ahmed@example.com|1
SUCCESS|STAGIAIRE_CREATED|2

STAGIAIRE|GET_BY_ID|2
SUCCESS|STAGIAIRE_FOUND|2|Ahmed|Benali|Male|2003-05-12|Tiaret|0550123456|ahmed@example.com|2026-12-04|1|Groupe 01|1|Cyber Security|CybSec
```
