import { Component,
OnInit }
from '@angular/core';
import { FormBuilder,
FormGroup,
Validators }
from '@angular/forms';
import { MatTableDataSource }
from '@angular/material/table';
import { Entry,
CreateEntryRequest }
from '../models/entry.model';
import { EntryService }
from '../services/entry.service';
@Component(
    { selector: 'app-entries',
    templateUrl: './entries.component.html',
    styleUrls: ['./entries.component.css'] }
) export class EntriesComponent implements OnInit { machines = ['IMM-01', 'IMM-02', 'IMM-03'];
displayedColumns = ['hour', 'producedQty', 'rejectedQty', 'actions'];
dataSource = new MatTableDataSource < Entry >([]);
form: FormGroup;
filterForm: FormGroup;
editingId: string | null = null;
errorMessage = '';
successMessage = '';
loading = false;
constructor(
    private fb: FormBuilder,
    private service: EntryService
) { const today = new Date().toISOString().slice(0, 10);
this.form = this.fb.group(
    { machineId: ['IMM-01', Validators.required],
    shiftDate: [today, Validators.required],
    hour: [0, [Validators.required, Validators.min(0), Validators.max(23)]], producedQty: [0, [Validators.required, Validators.min(0)]], rejectedQty: [0, [Validators.required, Validators.min(0)]] }); this.filterForm = this.fb.group({ machineId: ['IMM-01', Validators.required],
    date: [today, Validators.required] }
);
} ngOnInit(): void { this.loadEntries();
} loadEntries(): void { if (this.filterForm.invalid) { this.filterForm.markAllAsTouched();
return;
} const v = this.filterForm.value;
this.loading = true;
this.errorMessage = '';
this.service.getEntries(v.machineId, v.date).subscribe(
    rows => { this.dataSource.data = rows;
this.loading = false;
},
e => this.handleError(e)
);
} save(): void { this.errorMessage = '';
this.successMessage = '';
if (this.form.invalid) { this.form.markAllAsTouched();
return;
} const v = this.form.value;
if (v.rejectedQty > v.producedQty) { this.errorMessage = 'Rejected quantity cannot exceed produced quantity';
return;
} if (this.editingId) { this.service.updateEntry(
    this.editingId,
    { producedQty: v.producedQty,
    rejectedQty: v.rejectedQty }
).subscribe(
    () => { this.successMessage = 'Entry updated successfully';
this.resetForm();
this.loadEntries();
},
e => this.handleError(e)
);
}
else { const body: CreateEntryRequest = { machineId: v.machineId,
shiftDate: v.shiftDate,
hour: Number(v.hour),
producedQty: Number(v.producedQty),
rejectedQty: Number(v.rejectedQty) };
this.service.createEntry(body).subscribe(
    () => { this.successMessage = 'Entry saved successfully';
this.resetForm();
this.loadEntries();
},
e => this.handleError(e)
);
} } edit(row: Entry): void { this.editingId = row.entryId;
this.form.patchValue(
    { machineId: row.machineId,
    shiftDate: row.shiftDate,
    hour: row.hour,
    producedQty: row.producedQty,
    rejectedQty: row.rejectedQty }
);
this.form.get('machineId') ?.disable();
this.form.get('shiftDate') ?.disable();
this.form.get('hour') ?.disable();
this.successMessage = 'Editing quantities for the selected hourly entry';
} delete(row: Entry): void { if (
    ! confirm(
        `Delete production entry for ${row.machineId}, ${row.shiftDate}, hour ${row.hour}?`
    )
) return;
this.service.deleteEntry(row.entryId).subscribe(
    () => { this.successMessage = 'Entry deleted successfully';
this.loadEntries();
},
e => this.handleError(e)
);
} resetForm(): void { this.editingId = null;
this.form.enable();
const f = this.filterForm.value;
this.form.reset(
    { machineId: f.machineId || 'IMM-01',
    shiftDate: f.date || new Date().toISOString().slice(0, 10),
    hour: 0,
    producedQty: 0,
    rejectedQty: 0 }
);
} cancelEdit(): void { this.resetForm();
this.errorMessage = '';
} private handleError(e: any): void { this.loading = false;
this.errorMessage = e ?.error ?.message || 'Unable to complete the request. Check that the backend and DynamoDB Local are running.';
} }
