import { Component, inject } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButton } from '@angular/material/button';
import { MatCheckbox } from '@angular/material/checkbox';
import { MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInput } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { ApiService } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';
import { todayIso } from '../../core/dates';
import { requiredText } from '../../core/errors';
import { Department, Role, RoleName, User } from '../../core/models';
import { FormDialog } from '../../shared/form-dialog';
import { ROLE_LABELS } from '../../shared/labels';

export interface EmployeeDialogData { user?: User; users: User[]; roles: Role[]; departments: Department[]; }

@Component({
  imports: [MatButton, MatCheckbox, MatDialogModule, MatFormFieldModule, MatInput, MatSelectModule, ReactiveFormsModule],
  templateUrl: './employee.dialog.html',
})
export class EmployeeDialog extends FormDialog {
  private readonly api = inject(ApiService);
  protected readonly data = inject<EmployeeDialogData>(MAT_DIALOG_DATA);
  protected readonly user = this.data.user;
  protected readonly roleLabels = ROLE_LABELS;
  protected readonly managers = this.data.users.filter(
    (item) => item.role === 'MANAGER' && item.active && item.id !== this.user?.id);

  protected readonly form = inject(NonNullableFormBuilder).group({
    employeeCode: [this.user?.employeeCode ?? '', [requiredText, Validators.pattern(/^\s*[A-Za-z0-9-]{3,20}\s*$/)]],
    fullName: [this.user?.fullName ?? '', [requiredText, Validators.maxLength(100)]],
    email: [this.user?.email ?? '', [Validators.required, Validators.email, Validators.maxLength(150)]],
    designation: [this.user?.designation ?? '', [requiredText, Validators.maxLength(100)]],
    joiningDate: [this.user?.joiningDate ?? todayIso(), Validators.required],
    role: [this.user?.role ?? ('EMPLOYEE' as RoleName), Validators.required],
    departmentId: [this.user?.departmentId ?? (null as number | null), Validators.required],
    managerId: [this.user?.managerId ?? (null as number | null)],
    active: [this.user?.active ?? true],
    password: ['', [
      ...(this.user ? [] : [Validators.required]), Validators.minLength(8), Validators.maxLength(72),
    ]],
  });
  /** HR cannot change its own role or lock itself out. The backend enforces this too. */
  protected readonly isSelf = this.user?.id === inject(AuthService).user()?.id;

  constructor() {
    super();
    if (this.isSelf) {
      this.form.controls.role.disable();
      this.form.controls.active.disable();
      // Changing your own password belongs in the account menu, which asks for the current one.
      this.form.controls.password.disable();
    }
  }

  protected request() {
    return this.api.users.save(this.user?.id, this.form.getRawValue());
  }
}
