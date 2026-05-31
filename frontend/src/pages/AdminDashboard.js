import React, { useState, useEffect } from 'react';
import { getBooks, addBook, deleteBook, getMembers, getAllRecords, getOverdueRecords, borrowBook, returnBook } from '../services/api';

function AdminDashboard({ user, onLogout }) {
  const [tab, setTab] = useState('dashboard');
  const [books, setBooks] = useState([]);
  const [members, setMembers] = useState([]);
  const [records, setRecords] = useState([]);
  const [overdue, setOverdue] = useState([]);
  const [search, setSearch] = useState('');
  const [showModal, setShowModal] = useState(false);
  const [newBook, setNewBook] = useState({ title:'', author:'', isbn:'', category:'', totalCopies:1, publisher:'', year:'' });
  const [msg, setMsg] = useState('');

  useEffect(() => {
    loadAll();
  }, []);

  const loadAll = async () => {
    try {
      const [b, m, r, o] = await Promise.all([getBooks(), getMembers(), getAllRecords(), getOverdueRecords()]);
      setBooks(b.data);
      setMembers(m.data);
      setRecords(r.data);
      setOverdue(o.data);
    } catch (e) {}
  };

  const handleSearch = async (e) => {
    const val = e.target.value;
    setSearch(val);
    const res = await getBooks(val);
    setBooks(res.data);
  };

  const handleAddBook = async (e) => {
    e.preventDefault();
    try {
      const res = await addBook(newBook);
      if (res.data.success) {
        setMsg('Book added successfully!');
        setShowModal(false);
        setNewBook({ title:'', author:'', isbn:'', category:'', totalCopies:1, publisher:'', year:'' });
        loadAll();
        setTimeout(() => setMsg(''), 3000);
      }
    } catch (e) { setMsg('Failed to add book'); }
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this book?')) return;
    await deleteBook(id);
    loadAll();
  };

  const handleReturn = async (recordId) => {
    await returnBook(recordId);
    setMsg('Book returned successfully!');
    loadAll();
    setTimeout(() => setMsg(''), 3000);
  };

  const borrowed = records.filter(r => r.status === 'BORROWED').length;
  const returned = records.filter(r => r.status === 'RETURNED').length;

  return (
    <div>
      <div className="navbar">
        <h2>📚 LibraryMS — Admin Panel</h2>
        <div className="nav-right">
          <span>Welcome, {user.name}</span>
          <button className="btn-logout" onClick={onLogout}>Logout</button>
        </div>
      </div>

      <div className="tabs">
        {['dashboard','books','members','records','overdue'].map(t => (
          <button key={t} className={`tab-btn ${tab===t?'active':''}`} onClick={() => setTab(t)}>
            {t.charAt(0).toUpperCase() + t.slice(1)}
            {t==='overdue' && overdue.length > 0 && <span style={{marginLeft:6, background:'#e53935', color:'white', borderRadius:'10px', padding:'1px 7px', fontSize:11}}>{overdue.length}</span>}
          </button>
        ))}
      </div>

      <div className="content">
        {msg && <div className="success-msg" style={{marginBottom:16}}>{msg}</div>}

        {tab === 'dashboard' && (
          <>
            <div className="stats-grid">
              <div className="stat-card"><div className="stat-number">{books.length}</div><div className="stat-label">Total Books</div></div>
              <div className="stat-card"><div className="stat-number">{members.length}</div><div className="stat-label">Total Members</div></div>
              <div className="stat-card"><div className="stat-number">{borrowed}</div><div className="stat-label">Books Borrowed</div></div>
              <div className="stat-card"><div className="stat-number">{overdue.length}</div><div className="stat-label" style={{color:'#e53935'}}>Overdue Books</div></div>
            </div>
            <div className="table-wrap">
              <div className="table-header"><h3>Recent Borrow Records</h3></div>
              <table>
                <thead><tr><th>Member</th><th>Book</th><th>Borrow Date</th><th>Due Date</th><th>Status</th></tr></thead>
                <tbody>
                  {records.slice(0,5).map(r => (
                    <tr key={r.id}>
                      <td>{r.userName}</td>
                      <td>{r.bookTitle}</td>
                      <td>{r.borrowDate}</td>
                      <td>{r.dueDate}</td>
                      <td><span className={`badge badge-${r.status==='RETURNED'?'success':r.status==='OVERDUE'?'danger':'info'}`}>{r.status}</span></td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </>
        )}

        {tab === 'books' && (
          <div className="table-wrap">
            <div className="table-header">
              <h3>Books ({books.length})</h3>
              <div style={{display:'flex', gap:10}}>
                <input className="search-box" placeholder="Search books..." value={search} onChange={handleSearch} />
                <button className="btn btn-primary" onClick={() => setShowModal(true)}>+ Add Book</button>
              </div>
            </div>
            <table>
              <thead><tr><th>Title</th><th>Author</th><th>Category</th><th>ISBN</th><th>Available</th><th>Action</th></tr></thead>
              <tbody>
                {books.map(b => (
                  <tr key={b.id}>
                    <td>{b.title}</td>
                    <td>{b.author}</td>
                    <td>{b.category}</td>
                    <td>{b.isbn}</td>
                    <td><span className={`badge badge-${b.availableCopies>0?'success':'danger'}`}>{b.availableCopies}/{b.totalCopies}</span></td>
                    <td><button className="btn btn-danger btn-sm" onClick={() => handleDelete(b.id)}>Delete</button></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {tab === 'members' && (
          <div className="table-wrap">
            <div className="table-header"><h3>Members ({members.length})</h3></div>
            <table>
              <thead><tr><th>Name</th><th>Email</th><th>Phone</th><th>Address</th></tr></thead>
              <tbody>
                {members.map(m => (
                  <tr key={m.id}>
                    <td>{m.name}</td>
                    <td>{m.email}</td>
                    <td>{m.phone || '-'}</td>
                    <td>{m.address || '-'}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {tab === 'records' && (
          <div className="table-wrap">
            <div className="table-header"><h3>All Borrow Records ({records.length})</h3></div>
            <table>
              <thead><tr><th>Member</th><th>Book</th><th>Borrow Date</th><th>Due Date</th><th>Return Date</th><th>Fine</th><th>Status</th><th>Action</th></tr></thead>
              <tbody>
                {records.map(r => (
                  <tr key={r.id}>
                    <td>{r.userName}</td>
                    <td>{r.bookTitle}</td>
                    <td>{r.borrowDate}</td>
                    <td>{r.dueDate}</td>
                    <td>{r.returnDate || '-'}</td>
                    <td>{r.fine > 0 ? `₹${r.fine}` : '-'}</td>
                    <td><span className={`badge badge-${r.status==='RETURNED'?'success':r.status==='OVERDUE'?'danger':'info'}`}>{r.status}</span></td>
                    <td>{r.status === 'BORROWED' && <button className="btn btn-success btn-sm" onClick={() => handleReturn(r.id)}>Return</button>}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {tab === 'overdue' && (
          <div className="table-wrap">
            <div className="table-header"><h3>Overdue Books ({overdue.length})</h3></div>
            <table>
              <thead><tr><th>Member</th><th>Book</th><th>Due Date</th><th>Action</th></tr></thead>
              <tbody>
                {overdue.map(r => (
                  <tr key={r.id}>
                    <td>{r.userName}</td>
                    <td>{r.bookTitle}</td>
                    <td style={{color:'#e53935', fontWeight:600}}>{r.dueDate}</td>
                    <td><button className="btn btn-success btn-sm" onClick={() => handleReturn(r.id)}>Mark Returned</button></td>
                  </tr>
                ))}
                {overdue.length === 0 && <tr><td colSpan={4} style={{textAlign:'center', color:'#888', padding:24}}>No overdue books</td></tr>}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {showModal && (
        <div className="modal-overlay" onClick={() => setShowModal(false)}>
          <div className="modal" onClick={e => e.stopPropagation()}>
            <h3>Add New Book</h3>
            <form onSubmit={handleAddBook}>
              <div className="form-group"><label>Title</label><input value={newBook.title} onChange={e => setNewBook({...newBook, title:e.target.value})} required /></div>
              <div className="form-group"><label>Author</label><input value={newBook.author} onChange={e => setNewBook({...newBook, author:e.target.value})} required /></div>
              <div className="form-row">
                <div className="form-group"><label>ISBN</label><input value={newBook.isbn} onChange={e => setNewBook({...newBook, isbn:e.target.value})} required /></div>
                <div className="form-group"><label>Category</label>
                  <select value={newBook.category} onChange={e => setNewBook({...newBook, category:e.target.value})}>
                    <option>Fiction</option><option>Technology</option><option>Education</option><option>Science</option><option>History</option><option>Other</option>
                  </select>
                </div>
              </div>
              <div className="form-row">
                <div className="form-group"><label>Publisher</label><input value={newBook.publisher} onChange={e => setNewBook({...newBook, publisher:e.target.value})} /></div>
                <div className="form-group"><label>Year</label><input type="number" value={newBook.year} onChange={e => setNewBook({...newBook, year:e.target.value})} /></div>
              </div>
              <div className="form-group"><label>Total Copies</label><input type="number" min="1" value={newBook.totalCopies} onChange={e => setNewBook({...newBook, totalCopies:e.target.value})} /></div>
              <div className="modal-actions">
                <button type="button" className="btn" onClick={() => setShowModal(false)}>Cancel</button>
                <button type="submit" className="btn btn-primary">Add Book</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

export default AdminDashboard;
