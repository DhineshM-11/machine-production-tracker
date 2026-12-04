import { NgModule }
from '@angular/core';
import { CommonModule }
from '@angular/common';
import { ReactiveFormsModule }
from '@angular/forms';
import { EntriesComponent }
from './entries.component';
import { MatFormFieldModule }
from '@angular/material/form-field';
import { MatSelectModule }
from '@angular/material/select';
import { MatInputModule }
from '@angular/material/input';
import { MatButtonModule }
from '@angular/material/button';
import { MatTableModule }
from '@angular/material/table';
import { MatChipsModule }
from '@angular/material/chips';
@NgModule(
    { declarations: [EntriesComponent],
    imports: [CommonModule, ReactiveFormsModule, MatFormFieldModule, MatSelectModule, MatInputModule, MatButtonModule, MatTableModule, MatChipsModule],
    exports: [EntriesComponent] }
) export class EntriesModule { }