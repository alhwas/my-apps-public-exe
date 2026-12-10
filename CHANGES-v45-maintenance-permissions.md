# AndroidPlus Kotlin v1.0.45 — maintenance record permissions

- Admins can edit or delete any maintenance record.
- Employees can edit/delete only records attributed to their authenticated username; app controls and Worker checks use exact matching.
- New record creator attribution is assigned from the authenticated Worker identity, not trusted from submitted JSON.
- Existing record creator metadata is preserved on update. Legacy rows fall back to stored creator/employee/person attribution. Unattributed legacy rows are not claimable by an employee.
- Deletion requires confirmation in the app and uses the protected `DELETE /maintenance/entries` route. The Worker audits successful deletion.
- Bulk `PUT /maintenance` cannot delete a record by omission; unauthorized changes are rejected.
- All unrelated endpoints are retained. No deployment was performed.
