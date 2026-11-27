# Cookly Security Specification

## 1. Data Invariants
1. **User Isolation**: Every `/users/{uid}` document and `/users/{uid}/savedRecipes/{recipeId}` subdocument can only be read, created, updated, or deleted when `request.auth.uid == uid`.
2. **Identity Integrity**: On create/update, `uid` / `userId` in payload must match `request.auth.uid` and the path parameter.
3. **Immutability**: `uid`, `createdAt`, `userId`, and `conversationId` cannot be mutated after document creation.
4. **Master Gate on Subcollections**: Access to `/conversations/{conversationId}/messages/{messageId}` verifies the parent `/conversations/{conversationId}` document belongs to `request.auth.uid`.
5. **Bounded Payloads & IDs**: All document IDs match `^[a-zA-Z0-9_\-]+$` (<= 128 chars), strings have strict `.size()` limits, and arrays have bounded sizes.
6. **No Client-Side Catalog Tampering**: `/recipes/{recipeId}` is read-only from clients; writes are blocked by default.

## 2. Adversarial Test Matrix (Dirty Dozen)
1. Unauthenticated read on `/users/{uid}` -> `PERMISSION_DENIED`
2. Cross-user read on `/users/other_uid` -> `PERMISSION_DENIED`
3. Shadow field injection (`isAdmin: true`) on `/users/{uid}` create -> `PERMISSION_DENIED`
4. Mutating `uid` or `createdAt` on `/users/{uid}` update -> `PERMISSION_DENIED`
5. Oversized `displayName` (> 80 chars) on `/users/{uid}` -> `PERMISSION_DENIED`
6. Cross-user saved recipe write on `/users/other_uid/savedRecipes/r1` -> `PERMISSION_DENIED`
7. Mismatched `userId` inside `savedRecipes` payload -> `PERMISSION_DENIED`
8. Unbounded `ingredients` array (> 50 items) in `savedRecipes` -> `PERMISSION_DENIED`
9. Invalid `difficulty` enum in `savedRecipes` -> `PERMISSION_DENIED`
10. Blanket list query on `/conversations` without `userId == request.auth.uid` -> `PERMISSION_DENIED`
11. Writing a message to another user's `/conversations/{otherConvId}/messages/{msgId}` -> `PERMISSION_DENIED`
12. Client write attempt to `/recipes/{recipeId}` -> `PERMISSION_DENIED`
