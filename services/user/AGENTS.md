# services/user

Manages users and related contact info, 1:1 relation.
Users without parentId are considered as accounts (see UserEntity.isAccount field).

Accounts manages users via 1:M relation via parentId.

Deleting account should delete related users by parentId.
