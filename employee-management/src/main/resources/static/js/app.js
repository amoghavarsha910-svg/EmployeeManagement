const API = '/api/v1/employees';
const modalElement = document.getElementById('employeeModal');
const employeeModal = new bootstrap.Modal(modalElement);
const form = document.getElementById('employeeForm');
const rows = document.getElementById('employeeRows');
const alertRegion = document.getElementById('alertRegion');
const today = new Date().toISOString().slice(0, 10);
document.getElementById('doj').max = today;
const empNameInput = document.getElementById('empName');
const genderInputs = [...form.querySelectorAll('input[name="gender"]')];
const genderFeedback = document.getElementById('genderFeedback');

function setGenderFeedbackVisible(visible) {
  genderFeedback.classList.toggle('d-block', visible);
}

empNameInput.addEventListener('beforeinput', (event) => {
  if (event.data && /[^A-Za-z]/.test(event.data)) event.preventDefault();
});
empNameInput.addEventListener('input', () => {
  const cleanValue = empNameInput.value.replace(/[^A-Za-z]/g, '');
  if (empNameInput.value !== cleanValue) empNameInput.value = cleanValue;
});
genderInputs.forEach((input) => input.addEventListener('change', () => setGenderFeedbackVisible(false)));
form.addEventListener('reset', () => setGenderFeedbackVisible(false));

function showAlert(message, type = 'danger') {
  alertRegion.className = `alert alert-${type} alert-dismissible fade show`;
  alertRegion.replaceChildren(document.createTextNode(message));
  const close = document.createElement('button');
  close.type = 'button'; close.className = 'btn-close'; close.setAttribute('data-bs-dismiss', 'alert'); close.setAttribute('aria-label', 'Close');
  alertRegion.append(close);
  window.scrollTo({ top: 0, behavior: 'smooth' });
}

async function request(url, options = {}) {
  const response = await fetch(url, { headers: { 'Content-Type': 'application/json', ...(options.headers || {}) }, ...options });
  if (response.status === 204) return null;
  const data = await response.json().catch(() => ({}));
  if (!response.ok) {
    const details = data.fieldErrors ? Object.values(data.fieldErrors).join(' ') : data.message;
    throw new Error(details || `Request failed (${response.status})`);
  }
  return data;
}

function displayDate(value) {
  if (!value) return '—';
  const [year, month, day] = value.split('-').map(Number);
  return new Intl.DateTimeFormat(undefined, { day: '2-digit', month: 'short', year: 'numeric' }).format(new Date(year, month - 1, day));
}

function formatSalary(value) {
  return new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', minimumFractionDigits: 2 }).format(Number(value));
}

function makeCell(text, className = '') {
  const cell = document.createElement('td');
  if (className) cell.className = className;
  cell.textContent = text;
  return cell;
}

function renderEmployees(employees, label = 'Showing all employees') {
  rows.replaceChildren();
  document.getElementById('employeeCount').textContent = String(employees.length);
  document.getElementById('resultCount').textContent = `${employees.length} ${employees.length === 1 ? 'record' : 'records'}`;
  document.getElementById('listStatus').textContent = label;
  document.getElementById('emptyHint').hidden = employees.length !== 0;
  if (!employees.length) {
    const tr = document.createElement('tr');
    const td = makeCell('No employees found', 'text-center py-5 text-secondary'); td.colSpan = 6; tr.append(td); rows.append(tr);
    return;
  }
  employees.forEach((employee) => {
    const tr = document.createElement('tr');
    const person = document.createElement('td');
    const personWrap = document.createElement('div'); personWrap.className = 'person-cell';
    const avatar = document.createElement('span'); avatar.className = 'avatar'; avatar.textContent = employee.empName.trim().charAt(0) || '?';
    const nameWrap = document.createElement('div');
    const name = document.createElement('div'); name.className = 'person-name'; name.textContent = employee.empName;
    const caption = document.createElement('div'); caption.className = 'person-caption'; caption.textContent = 'Team member';
    nameWrap.append(name, caption); personWrap.append(avatar, nameWrap); person.append(personWrap);
    tr.append(person, makeCell(`#${employee.empNo}`, 'employee-id'), makeCell(displayDate(employee.doj)));
    const genderCell = document.createElement('td'); const gender = document.createElement('span'); gender.className = 'gender-pill'; gender.textContent = employee.gender; genderCell.append(gender); tr.append(genderCell);
    tr.append(makeCell(formatSalary(employee.bsalary), 'salary'));
    const actions = document.createElement('td'); actions.className = 'text-end text-nowrap';
    const edit = document.createElement('button'); edit.type = 'button'; edit.className = 'action-btn me-1'; edit.title = `Edit ${employee.empName}`; edit.setAttribute('aria-label', edit.title); edit.textContent = '✎'; edit.addEventListener('click', () => openEdit(employee));
    const remove = document.createElement('button'); remove.type = 'button'; remove.className = 'action-btn delete'; remove.title = `Delete ${employee.empName}`; remove.setAttribute('aria-label', remove.title); remove.textContent = '×'; remove.addEventListener('click', () => deleteEmployee(employee));
    actions.append(edit, remove); tr.append(actions); rows.append(tr);
  });
}

async function loadEmployees(url = API, label = 'Showing all employees') {
  try { renderEmployees(await request(url), label); }
  catch (error) { showAlert(error.message); }
}

function openCreate() {
  form.reset(); form.classList.remove('was-validated');
  setGenderFeedbackVisible(false);
  document.getElementById('empNo').value = '';
  document.getElementById('employeeModalTitle').textContent = 'Add employee';
  document.getElementById('saveEmployeeBtn').textContent = 'Save employee';
  employeeModal.show();
}

function openEdit(employee) {
  form.reset(); form.classList.remove('was-validated');
  setGenderFeedbackVisible(false);
  document.getElementById('empNo').value = employee.empNo;
  document.getElementById('empName').value = employee.empName;
  document.getElementById('doj').value = employee.doj;
  genderInputs.forEach((input) => { input.checked = input.value === employee.gender; });
  document.getElementById('bsalary').value = employee.bsalary;
  document.getElementById('employeeModalTitle').textContent = 'Edit employee';
  document.getElementById('saveEmployeeBtn').textContent = 'Save changes';
  employeeModal.show();
}

document.getElementById('addEmployeeBtn').addEventListener('click', openCreate);
form.addEventListener('submit', async (event) => {
  event.preventDefault();
  const dojInput = document.getElementById('doj');
  dojInput.setCustomValidity(dojInput.value && dojInput.value > today ? 'Date cannot be in the future' : '');
  if (!form.checkValidity()) { form.classList.add('was-validated'); setGenderFeedbackVisible(!form.querySelector('input[name="gender"]:checked')); return; }
  setGenderFeedbackVisible(false);
  const empNo = document.getElementById('empNo').value;
  const payload = { empName: document.getElementById('empName').value.trim(), doj: dojInput.value,
    gender: form.querySelector('input[name="gender"]:checked').value, bsalary: Number(document.getElementById('bsalary').value) };
  const saveButton = document.getElementById('saveEmployeeBtn'); saveButton.disabled = true;
  try {
    await request(empNo ? `${API}/${empNo}` : API, { method: empNo ? 'PUT' : 'POST', body: JSON.stringify(payload) });
    employeeModal.hide(); showAlert(empNo ? 'Employee updated successfully.' : 'Employee added successfully.', 'success');
    await loadEmployees();
  } catch (error) { showAlert(error.message); }
  finally { saveButton.disabled = false; }
});

async function deleteEmployee(employee) {
  if (!window.confirm(`Delete ${employee.empName}? This action cannot be undone.`)) return;
  try { await request(`${API}/${employee.empNo}`, { method: 'DELETE' }); showAlert('Employee deleted successfully.', 'success'); await loadEmployees(); }
  catch (error) { showAlert(error.message); }
}

document.getElementById('prefixBtn').addEventListener('click', () => {
  const letter = document.getElementById('prefixInput').value.trim();
  if (!letter) { showAlert('Enter a name prefix to run this report.'); return; }
  loadEmployees(`${API}/reports/prefix?letter=${encodeURIComponent(letter)}`, `Names starting with “${letter}”`);
});
document.getElementById('experienceBtn').addEventListener('click', () => {
  const years = document.getElementById('experienceInput').value;
  if (years === '' || Number(years) < 0 || !Number.isInteger(Number(years))) { showAlert('Enter a whole number of experience years (zero or greater).'); return; }
  loadEmployees(`${API}/reports/experience?years=${encodeURIComponent(years)}`, `At least ${years} years of experience`);
});
document.getElementById('salaryBtn').addEventListener('click', () => {
  const salary = document.getElementById('salaryInput').value;
  if (salary === '' || Number(salary) < 0 || !Number.isFinite(Number(salary))) { showAlert('Enter a minimum salary of zero or greater.'); return; }
  loadEmployees(`${API}/reports/salary?minSalary=${encodeURIComponent(salary)}`, `Salary of ${formatSalary(salary)} or more`);
});
document.getElementById('resetBtn').addEventListener('click', () => {
  document.getElementById('prefixInput').value = '';
  document.getElementById('experienceInput').value = '';
  document.getElementById('salaryInput').value = '';
  loadEmployees();
});

loadEmployees();
