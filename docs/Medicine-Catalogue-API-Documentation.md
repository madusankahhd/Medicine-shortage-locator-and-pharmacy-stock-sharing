# Medicine Catalogue API Documentation

## 1. Introduction

The Medicine Catalogue module was developed using Java Spring Boot and MongoDB. It provides REST APIs to manage medicine information, including adding, viewing, updating, deleting, searching and filtering medicines.

### Technologies Used
- Java
- Spring Boot
- MongoDB
- REST API
- Postman

**Base URL:** `http://localhost:8081/api/medicines`

## 2. Medicine Entity Structure

**MongoDB Collection:** `medicines`

| Field | Data Type | Required | Description |
|---|---|---|---|
| medicineId | String | Automatically generated | Unique medicine identifier |
| medicineName | String | Yes | Name of the medicine |
| genericName | String | Yes | Generic name |
| brandName | String | No | Brand name |
| category | String | Yes | Medicine category |
| strength | String | Yes | Medicine strength |
| dosageForm | String | Yes | Dosage form |
| description | String | No | Medicine description |

## 3. API Endpoints

| Operation | Method | Endpoint |
|---|---|---|
| Add medicine | POST | `/api/medicines` |
| Get all medicines | GET | `/api/medicines` |
| Get medicine by ID | GET | `/api/medicines/{id}` |
| Update medicine | PUT | `/api/medicines/{id}` |
| Delete medicine | DELETE | `/api/medicines/{id}` |
| Search by medicine name | GET | `/api/medicines/search?name={name}` |
| Filter by category | GET | `/api/medicines/category/{category}` |
| Search by generic name | GET | `/api/medicines/search/generic?name={name}` |
| Search by brand name | GET | `/api/medicines/search/brand?name={name}` |

## 4. Input Validation

The Medicine entity uses Jakarta Bean Validation through the `@NotBlank` annotation.

Mandatory fields:
- Medicine name
- Generic name
- Category
- Strength
- Dosage form

The controller uses `@Valid` when adding and updating medicines.

## 5. Example JSON Request

```json
{
  "medicineName": "Paracetamol",
  "genericName": "Paracetamol",
  "brandName": "Panadol",
  "category": "Pain Relief",
  "strength": "650mg",
  "dosageForm": "Tablet",
  "description": "Used to relieve pain and reduce fever."
}
```

## 6. CORS Configuration

The controller uses `@CrossOrigin(origins = "*")` to allow requests from different origins.

## 7. Conclusion

The Medicine Catalogue backend provides nine REST API endpoints to manage medicine information. It supports CRUD operations, searching, category filtering and input validation using Java Spring Boot and MongoDB.