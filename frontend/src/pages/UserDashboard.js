import React, { useState, useEffect } from 'react';
import { getBooks, getMyRecords, borrowBook } from '../services/api';

function UserDashboard({ user, onLogout }) {
  const [tab, setTab] = useState('books');
  const [books, setBooks] = useState([]);
  const [myRecords, setMyRecords] = useState([]);
  const [search, setSearch] = useState('');
  const [msg, setMsg] = useState({ text:'', type:'' });

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      const [b, r] = await Promise.all([getBooks(), getMyRecords(user.id)]);
      setBooks(b.data);
      setMyRecords(r.data);
    } catch (e) {}
  };

  const handleSearch = async (e) => {
    const val = e.target.value;
    setSearch(val);
    const res = await getBooks(val);
    setBooks(res.data);
  };

  const handleBorrow = async (bookId) => {
    try {
      const res = await borrowBook(user.id, bookId);
      if (res.data.success) {
        setMsg({ text: res.data.message, type: 'success' });
        loadData();
      } else {
        setMsg({ text: res.data.message, type: 'error' });
      }
    } catch (e) {
      setMsg({ text: 'Failed to borrow book', type: 'error' });
    }
    setTimeout(() => setMsg({ text:'', type:'' }), 3000);
  };

  const activeBorrows = myRecords.filter(r => r.status === 'BORROWED').length;

  return (
    <div>
      <div className="navbar">
        <h2>📚 LibraryMS</h2>
        <div className="nav-right">
          <span>Welcome, {user.name}</span>
          <button className="btn-logout" onClick={onLogout}>Logout</button>
        </div>
      </div>

      <div className="tabs">
        <button className={`tab-btn ${tab==='books'?'active':''}`} onClick={() => setTab('books')}>Browse Books</button>
        <button className={`tab-btn ${tab==='mybooks'?'active':''}`} onClick={() => setTab('mybooks')}>
          My Books {activeBorrows > 0 && <span style={{marginLeft:6, background:'#1a237e', color:'white', borderRadius:'10px', padding:'1px 7px', fontSize:11}}>{activeBorrows}</span>}
        </button>
      </div>

      <div className="content">
        {msg.text && <div className={msg.type==='success'?'success-msg':'error-msg'} style={{marginBottom:16}}>{msg.text}</div>}

        {tab === 'books' && (
          <div className="table-wrap">
            <div className="table-header">
              <h3>Available Books</h3>
              <input className="search-box" placeholder="Search by title, author, category..." value={search} onChange={handleSearch} />
            </div>
            <table>
              <thead><tr><th>Title</th><th>Author</th><th>Category</th><th>Publisher</th><th>Available</th><th>Action</th></tr></thead>
              <tbody>
                {books.map(b => (
                  <tr key={b.id}>
                    <td><strong>{b.title}</strong></td>
                    <td>{b.author}</td>
                    <td>{b.category}</td>
                    <td>{b.publisher || '-'}</td>
                    <td><span className={`badge badge-${b.availableCopies>0?'success':'danger'}`}>{b.availableCopies > 0 ? `${b.availableCopies} available` : 'Not available'}</span></td>
                    <td>
                      {b.availableCopies > 0
                        ? <button className="btn btn-primary btn-sm" onClick={() => handleBorrow(b.id)}>Borrow</button>
                        : <button className="btn btn-sm" disabled style={{cursor:'not-allowed', opacity:0.5}}>Unavailable</button>
                      }
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {tab === 'mybooks' && (
          <div className="table-wrap">
            <div className="table-header"><h3>My Borrow History</h3></div>
            <table>
              <thead><tr><th>Book Title</th><th>Borrow Date</th><th>Due Date</th><th>Return Date</th><th>Fine</th><th>Status</th></tr></thead>
              <tbody>
                {myRecords.map(r => (
                  <tr key={r.id}>
                    <td><strong>{r.bookTitle}</strong></td>
                    <td>{r.borrowDate}</td>
                    <td style={{color: r.status==='OVERDUE'?'#e53935':''}}>{r.dueDate}</td>
                    <td>{r.returnDate || '-'}</td>
                    <td>{r.fine > 0 ? <span style={{color:'#e53935', fontWeight:600}}>₹{r.fine}</span> : '-'}</td>
                    <td><span className={`badge badge-${r.status==='RETURNED'?'success':r.status==='OVERDUE'?'danger':'info'}`}>{r.status}</span></td>
                  </tr>
                ))}
                {myRecords.length === 0 && <tr><td colSpan={6} style={{textAlign:'center', color:'#888', padding:24}}>No borrow history yet</td></tr>}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}

export default UserDashboard;
